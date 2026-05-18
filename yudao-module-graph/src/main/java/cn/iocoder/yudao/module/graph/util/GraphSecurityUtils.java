package cn.iocoder.yudao.module.graph.util;
import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.UserRoleDO;
import cn.iocoder.yudao.module.system.dal.mysql.permission.UserRoleMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component("graphSecurity")
public class GraphSecurityUtils {

    @Resource
    private UserRoleMapper userRoleMapper;

    /**
     * 判断当前登录用户是否管理员
     * role_id = 1 即管理员
     */
    public boolean isAdmin() {

        Long userId = SecurityFrameworkUtils.getLoginUserId();

        if (userId == null) {
            return false;
        }

        List<UserRoleDO> roles =
                userRoleMapper.selectListByUserId(userId);

        if (CollUtil.isEmpty(roles)) {
            return false;
        }

        return roles.stream()
                .anyMatch(role ->
                        Objects.equals(role.getRoleId(), 1L));
    }
}