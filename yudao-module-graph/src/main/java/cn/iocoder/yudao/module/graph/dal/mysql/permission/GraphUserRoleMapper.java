package cn.iocoder.yudao.module.graph.dal.mysql.permission;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.graph.dal.dataobject.permission.GraphUserRoleDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GraphUserRoleMapper extends BaseMapperX<GraphUserRoleDO> {
}