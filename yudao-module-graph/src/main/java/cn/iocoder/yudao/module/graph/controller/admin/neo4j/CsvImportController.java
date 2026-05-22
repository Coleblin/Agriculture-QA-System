package cn.iocoder.yudao.module.graph.controller.admin.neo4j;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.graph.controller.admin.neo4j.vo.CsvImportRespVO;
import cn.iocoder.yudao.module.graph.controller.admin.neo4j.vo.CsvUploadReqVO;
import cn.iocoder.yudao.module.graph.dal.dataobject.neo4j.CsvImportLogDO;
import cn.iocoder.yudao.module.graph.service.neo4j.CsvImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "管理后台 - CSV 导入知识图谱")
@RestController
@RequestMapping("/graph/neo4j/csv")
@RequiredArgsConstructor
public class CsvImportController {

    private final CsvImportService csvImportService;

    @PostMapping("/upload")
    @Operation(summary = "上传CSV文件，导入Neo4j节点")
    @PreAuthorize("@ss.hasPermission('graph:neo4j:csv:import')")
    public CommonResult<CsvImportRespVO> uploadCsv(
            @RequestPart("file") MultipartFile file,
            @RequestPart("nodeType") String nodeType
    ) {
        CsvUploadReqVO reqVO = new CsvUploadReqVO();
        reqVO.setFile(file);
        reqVO.setNodeType(nodeType);
        return CommonResult.success(csvImportService.importCsvToNeo4j(reqVO));
    }

    @GetMapping("/logs")
    @Operation(summary = "查看CSV导入日志列表")
    @PreAuthorize("@ss.hasPermission('graph:neo4j:csv:query')")
    public CommonResult<List<CsvImportLogDO>> getImportLogs() { // 替换为DO
        return CommonResult.success(csvImportService.getImportLogs());
    }
}