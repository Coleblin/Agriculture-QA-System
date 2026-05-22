package cn.iocoder.yudao.module.graph.dal.mysql.neo4j;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.graph.dal.dataobject.neo4j.CsvImportLogDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CsvImportLogMapper extends BaseMapperX<CsvImportLogDO> {
}
