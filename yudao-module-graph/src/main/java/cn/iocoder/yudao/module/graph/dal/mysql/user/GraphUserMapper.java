// GraphUserMapper.java
package cn.iocoder.yudao.module.graph.dal.mysql.user;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.graph.dal.dataobject.user.GraphUserDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface GraphUserMapper extends BaseMapperX<GraphUserDO> {

    // 方法1: 使用 MyBatis Plus 的 Lambda 查询 (推荐)
    default GraphUserDO selectByUsername(String username) {
        return selectOne(GraphUserDO::getUsername, username);
    }
}