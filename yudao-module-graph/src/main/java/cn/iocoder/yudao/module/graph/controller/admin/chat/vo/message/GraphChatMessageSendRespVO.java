package cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 知识图谱 聊天消息发送 Response VO")
@Data
public class GraphChatMessageSendRespVO {

    @Schema(description = "发送消息", required = true)
    private Message send;

    @Schema(description = "接收消息", required = true)
    private Message receive;

    @Schema(description = "消息")
    @Data
    public static class Message {

        @Schema(description = "编号", required = true, example = "1024")
        private Long id;

        @Schema(description = "消息类型", required = true, example = "user")
        private String type; // user-用户问题 / system-系统回答

        @Schema(description = "聊天内容", required = true, example = "你好，你好啊")
        private String content;

        @Schema(description = "渲染图表")
        private String graph;

        @Schema(description = "创建时间", required = true)
        private LocalDateTime createTime;

    }

}