package cn.iocoder.yudao.module.graph.controller.admin.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
@Schema(description = "登录请求")
public class GraphLoginReqVO {
    @Schema(description = "用户名", required = true)
    @NotEmpty(message = "用户名不能为空")
    private String username;

    @Schema(description = "密码", required = true)
    @NotEmpty(message = "密码不能为空")
    private String password;
}