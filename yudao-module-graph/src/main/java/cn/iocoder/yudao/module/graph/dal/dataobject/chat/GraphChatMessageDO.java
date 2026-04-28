package cn.iocoder.yudao.module.graph.dal.dataobject.chat;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@TableName(value = "graph_chat_message", autoResultMap = true)
@KeySequence("graph_chat_message_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphChatMessageDO extends BaseDO {

    @TableId
    private Long id;

    private Long conversationId;    // 对话编号
    private Long userId;            // 用户编号
    private String type;            // user / system
    private String content;         // 消息内容
    private Boolean useContext;      // 是否携带上下文

    // 知识图谱专属字段
    private String parsedEntity;     // 解析出的实体
    private String parsedRelation;   // 解析出的关系
    private String cypherQuery;      // 生成的 Cypher
    private String kgAnswer;         // 图谱原始答案
    private Integer responseTimeMs;  // 响应耗时

}