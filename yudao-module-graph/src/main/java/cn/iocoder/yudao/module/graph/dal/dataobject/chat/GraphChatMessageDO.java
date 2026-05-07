package cn.iocoder.yudao.module.graph.dal.dataobject.chat;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@TableName(value = "graph_chat_message", autoResultMap = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphChatMessageDO {

    @TableId(type = IdType.AUTO)   // 对应 AUTO_INCREMENT
    private Long id;
    private Long tenantId;

    private Long conversationId;
    private Long userId;
    private String type;
    private String content;
    private Boolean useContext;

    // 知识图谱专属字段
    private String parsedEntity;
    private String parsedRelation;
    private String cypherQuery;
    private String kgAnswer;
    private Integer responseTimeMs;
    private String graph;           // 存储图谱 JSON

    // 时间字段
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}