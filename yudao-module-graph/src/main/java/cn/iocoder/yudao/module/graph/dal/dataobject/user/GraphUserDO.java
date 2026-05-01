package cn.iocoder.yudao.module.graph.dal.dataobject.user;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("system_user")
@Data
public class GraphUserDO {
    @TableId
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private Integer status;
    private Long tenantId;
    private Boolean deleted;
}