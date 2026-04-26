package cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 知识图谱 聊天消息发送 Response VO")
@Data
public class AiChatMessageSendRespVO {

    @Schema(description = "发送消息", requiredMode = Schema.RequiredMode.REQUIRED)
    private Message send;

    @Schema(description = "接收消息", requiredMode = Schema.RequiredMode.REQUIRED)
    private Message receive;

    @Schema(description = "消息")
    @Data
    public static class Message {

        @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
        private Long id;

        @Schema(description = "消息类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "user")
        private String type; // user-用户问题 / system-系统回答

        @Schema(description = "聊天内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "你好，你好啊")
        private String content;

        // ======================== 知识图谱专属字段（仅接收消息有） ========================
        @Schema(description = "解析出的实体", example = "张三")
        private String parsedEntity;

        @Schema(description = "解析出的关系", example = "父亲")
        private String parsedRelation;

        @Schema(description = "知识图谱返回的原始答案", example = "李四")
        private String kgAnswer;

        @Schema(description = "接口响应耗时（毫秒）", example = "120")
        private Integer responseTimeMs;

        @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
        private LocalDateTime createTime;

    }

}