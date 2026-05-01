package cn.iocoder.yudao.module.graph.dal.mysql.user;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
// 【核心修正】必须导入graph模块自己的AdminUserDO，绝对不能导入system模块的
import cn.iocoder.yudao.module.graph.dal.dataobject.user.AdminUserDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AdminUserMapper extends BaseMapperX<AdminUserDO> {

    // 【核心修正】返回值是graph模块的AdminUserDO，和泛型完全匹配
    default AdminUserDO selectByUsername(String username) {
        return selectOne(new LambdaQueryWrapperX<AdminUserDO>()
                .eq(AdminUserDO::getUsername, username)
        );
    }

    default AdminUserDO selectByMobile(String mobile) {
        return selectOne(AdminUserDO::getMobile, mobile);
    }

    default List<AdminUserDO> selectListByDeptId(Long deptId) {
        return selectList(AdminUserDO::getDeptId, deptId);
    }
}