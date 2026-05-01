package cn.iocoder.yudao.module.graph.dal.mysql.user;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.graph.dal.dataobject.user.GraphUserDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GraphUserMapper extends BaseMapperX<GraphUserDO> {
}