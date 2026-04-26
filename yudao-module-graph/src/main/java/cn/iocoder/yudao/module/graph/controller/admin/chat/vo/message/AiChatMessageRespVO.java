package cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 知识图谱 聊天消息 Response VO")
@Data
public class AiChatMessageRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "对话编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    private Long conversationId;

    @Schema(description = "消息类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "user")
    private String type; // user-用户问题 / system-系统回答

    @Schema(description = "用户编号", example = "4096")
    private Long userId;

    @Schema(description = "聊天内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "你好，你好啊")
    private String content;

    @Schema(description = "是否携带上下文", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean useContext;

    // ======================== 知识图谱专属字段 ========================
    @Schema(description = "解析出的实体", example = "张三")
    private String parsedEntity;

    @Schema(description = "解析出的关系", example = "父亲")
    private String parsedRelation;

    @Schema(description = "生成的 Neo4j Cypher 查询语句", example = "MATCH (p:Person {name: '张三'}) RETURN p")
    private String cypherQuery;

    @Schema(description = "知识图谱返回的原始答案", example = "李四")
    private String kgAnswer;

    @Schema(description = "接口响应耗时（毫秒）", example = "120")
    private Integer responseTimeMs;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-04-25 20:00:00")
    private LocalDateTime createTime;

}