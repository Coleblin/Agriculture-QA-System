package cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 知识图谱 聊天消息 Response VO")
@Data
public class GraphChatMessageRespVO {

    @Schema(description = "编号", required = true, example = "1024")
    private Long id;

    @Schema(description = "对话编号", required = true, example = "2048")
    private Long conversationId;

    @Schema(description = "消息类型", required = true, example = "user")
    private String type; // user-用户问题 / system-系统回答

    @Schema(description = "用户编号", example = "4096")
    private Long userId;

    @Schema(description = "聊天内容", required = true, example = "你好，你好啊")
    private String content;

    @Schema(description = "图谱 JSON 字符串", example = "[]")
    private String graph;

    @Schema(description = "创建时间", required = true, example = "2026-04-25 20:00:00")
    private LocalDateTime createTime;

}