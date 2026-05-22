package cn.iocoder.yudao.module.graph.service.neo4j;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.graph.controller.admin.neo4j.vo.CsvImportRespVO;
import cn.iocoder.yudao.module.graph.controller.admin.neo4j.vo.CsvUploadReqVO;
import cn.iocoder.yudao.module.graph.dal.dataobject.neo4j.CsvImportLogDO;
import cn.iocoder.yudao.module.graph.dal.mysql.neo4j.CsvImportLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.opencsv.CSVReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.Values;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

@Service
@Slf4j
@RequiredArgsConstructor
public class CsvImportServiceImpl implements CsvImportService {

    private final Driver neo4jDriver;
    private final CsvImportLogMapper csvImportLogMapper;

    // 配置文件大小限制（MB）
    @Value("${graph.csv.upload.max-size:20}")
    private long maxFileSizeMB;

    // Neo4j批量导入大小（每200条执行一次）
    @Value("${graph.csv.neo4j.batch-size:200}")
    private int neo4jBatchSize;

    // 校验NodeType的合法正则（首字母必须为字母，仅支持字母、数字、下划线）
    private static final Pattern NODE_TYPE_PATTERN = Pattern.compile("^[a-zA-Z][a-zA-Z0-9_]*$");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CsvImportRespVO importCsvToNeo4j(CsvUploadReqVO reqVO) {
        MultipartFile file = reqVO.getFile();
        String nodeType = reqVO.getNodeType();

        // 1. 基础校验
        validateFileAndNodeType(file, nodeType);

        Long loginUserId = SecurityFrameworkUtils.getLoginUserId();
        if (loginUserId == null) {
            throw new ServiceException(401, "用户未登录，请先登录");
        }

        // 2. 初始化日志DO
        CsvImportLogDO logDO = new CsvImportLogDO();
        logDO.setFileName(file.getOriginalFilename());
        logDO.setImportTime(LocalDateTime.now());
        logDO.setCreator(String.valueOf(loginUserId));

        // 3. 解析CSV
        List<String[]> csvData;
        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            csvData = reader.readAll();
        } catch (Exception e) {
            log.error("CSV解析失败，文件名：{}，操作人ID：{}", file.getOriginalFilename(), loginUserId, e);
            throw new ServiceException(500, "CSV解析失败：" + e.getMessage());
        }

        if (csvData.isEmpty()) {
            throw new ServiceException(400, "CSV文件无数据");
        }

        // 强制校验表头必须包含id字段（Neo4j节点唯一标识）
        String[] headers = csvData.get(0);
        boolean hasIdColumn = false;
        for (String header : headers) {
            if ("id".equalsIgnoreCase(header.trim())) {
                hasIdColumn = true;
                break;
            }
        }
        if (!hasIdColumn) {
            throw new ServiceException(400, "CSV表头必须包含'id'字段（作为Neo4j节点唯一标识）");
        }

        List<String[]> dataRows = csvData.subList(1, csvData.size());
        int total = dataRows.size();
        int success = 0;
        int fail = 0;
        StringBuilder errorMsg = new StringBuilder();

        // 4. 批量导入Neo4j（UNWIND语法，性能提升10倍+）
        try (Session session = neo4jDriver.session()) {
            List<Map<String, Object>> batchData = new ArrayList<>(neo4jBatchSize);

            for (String[] row : dataRows) {
                try {
                    Map<String, Object> props = new HashMap<>();
                    for (int i = 0; i < headers.length; i++) {
                        String header = headers[i].trim();
                        String value = i < row.length ? row[i].trim() : "";
                        props.put(header, value);
                    }

                    // 确保id存在且不为空
                    String id = props.get("id").toString().trim();
                    if (id.isEmpty()) {
                        id = UUID.randomUUID().toString();
                        props.put("id", id);
                    }

                    batchData.add(props);

                    // 达到批量大小则执行
                    if (batchData.size() >= neo4jBatchSize) {
                        executeBatch(session, nodeType, batchData);
                        success += batchData.size();
                        batchData.clear();
                    }
                } catch (Exception e) {
                    fail++;
                    String error = String.format("行异常：%s → %s;%n", Arrays.toString(row), e.getMessage());
                    errorMsg.append(error);
                    log.warn("导入Neo4j行失败，行数据：{}，操作人ID：{}", Arrays.toString(row), loginUserId, e);
                }
            }

            // 处理最后一批剩余数据
            if (!batchData.isEmpty()) {
                executeBatch(session, nodeType, batchData);
                success += batchData.size();
            }
        } catch (Exception e) {
            log.error("Neo4j批量导入会话异常，操作人ID：{}", loginUserId, e);
            throw new ServiceException(500, "Neo4j导入失败：" + e.getMessage());
        }

        // 5. 保存导入日志到MySQL
        logDO.setRecordCount(total);
        logDO.setSuccessCount(success);
        logDO.setFailCount(fail);
        // 异常信息截断（MySQL TEXT类型最大65535字符）
        String errorMsgStr = errorMsg.toString();
        if (errorMsgStr.length() > 65535) {
            errorMsgStr = errorMsgStr.substring(0, 65532) + "...（内容过长，已截断）";
        }
        logDO.setErrorMsg(errorMsgStr);
        csvImportLogMapper.insert(logDO);

        // 6. 构造返回结果
        CsvImportRespVO resp = new CsvImportRespVO();
        resp.setLogId(logDO.getId());
        resp.setFileName(logDO.getFileName());
        resp.setRecordCount(total);
        resp.setSuccessCount(success);
        resp.setFailCount(fail);
        resp.setSuccess(fail == 0);
        return resp;
    }

    @Override
    public List<CsvImportLogDO> getImportLogs() {
        // 按导入时间倒序+ID倒序（最新记录在最前面）
        return csvImportLogMapper.selectList(
                new LambdaQueryWrapper<CsvImportLogDO>()
                        .orderByDesc(CsvImportLogDO::getImportTime)
                        .orderByDesc(CsvImportLogDO::getId)
        );
    }

    /**
     * 批量执行Neo4j导入
     */
    private void executeBatch(Session session, String nodeType, List<Map<String, Object>> batchData) {
        String cql = String.format(
                "UNWIND $batch AS data " +
                        "MERGE (n:%s {id: data.id}) " +
                        "SET n += data",
                nodeType
        );
        session.run(cql, Values.parameters("batch", batchData));
    }

    /**
     * 校验文件和节点类型合法性
     */
    private void validateFileAndNodeType(MultipartFile file, String nodeType) {
        if (file.isEmpty()) {
            throw new ServiceException(400, "上传文件不能为空");
        }

        long maxSizeBytes = maxFileSizeMB * 1024 * 1024;
        if (file.getSize() > maxSizeBytes) {
            throw new ServiceException(400, String.format("文件大小超过限制（最大%dMB）", maxFileSizeMB));
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".csv")) {
            throw new ServiceException(400, "仅支持CSV格式文件");
        }

        if (!StringUtils.hasText(nodeType)) {
            throw new ServiceException(400, "节点类型不能为空");
        }
        if (!NODE_TYPE_PATTERN.matcher(nodeType).matches()) {
            throw new ServiceException(400, "节点类型非法（首字母必须为字母，仅支持字母、数字、下划线）");
        }
    }
}