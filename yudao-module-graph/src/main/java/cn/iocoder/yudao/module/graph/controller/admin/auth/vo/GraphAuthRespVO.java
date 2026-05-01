package cn.iocoder.yudao.module.graph.controller.admin.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "登录/注册/游客登录返回")
public class GraphAuthRespVO {
    private Long userId;
    private String token;
    private Integer visitor; // 1=游客 0=正常
}