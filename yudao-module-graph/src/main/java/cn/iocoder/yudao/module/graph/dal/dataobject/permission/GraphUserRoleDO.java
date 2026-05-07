// GraphUserRoleDO.java
package cn.iocoder.yudao.module.graph.dal.dataobject.permission;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("graph_user_role")
public class GraphUserRoleDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long roleId;
    private Long tenantId;     // 添加这个字段
}