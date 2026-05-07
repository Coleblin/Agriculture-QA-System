// GraphUserDO.java
package cn.iocoder.yudao.module.graph.dal.dataobject.user;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("graph_user")
public class GraphUserDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;
    private String nickname;
    private String email;      // 添加这个字段
    private String password;
    private String avatar;
    private Integer status;
    private Integer visitor;
    private Long tenantId;     // 添加这个字段

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}