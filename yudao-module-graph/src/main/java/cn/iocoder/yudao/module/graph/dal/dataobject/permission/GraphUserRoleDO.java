package cn.iocoder.yudao.module.graph.dal.dataobject.permission;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;



@TableName("system_user_role")
@Data
public class GraphUserRoleDO {
    @TableId
    private Long id;
    private Long userId;
    private Long roleId;
}