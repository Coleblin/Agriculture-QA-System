package cn.iocoder.yudao.module.graph.service.neo4j;

import cn.iocoder.yudao.module.graph.controller.admin.neo4j.vo.CsvImportRespVO;
import cn.iocoder.yudao.module.graph.controller.admin.neo4j.vo.CsvUploadReqVO;
import cn.iocoder.yudao.module.graph.dal.dataobject.neo4j.CsvImportLogDO;

import java.util.List;

public interface CsvImportService {
    CsvImportRespVO importCsvToNeo4j(CsvUploadReqVO reqVO);
    List<CsvImportLogDO> getImportLogs(); // 替换为DO
}