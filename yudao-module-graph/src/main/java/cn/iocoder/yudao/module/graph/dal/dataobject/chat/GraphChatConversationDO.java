package cn.iocoder.yudao.module.graph.dal.dataobject.chat;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.time.LocalDateTime;

@TableName("graph_chat_conversation")
@KeySequence("graph_chat_conversation_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphChatConversationDO extends BaseDO {

    public static final String TITLE_DEFAULT = "新对话";

    @TableId
    private Long id;

    private Long userId;        // 用户编号
    private String title;       // 对话标题
    private Boolean pinned;     // 是否置顶
    private LocalDateTime pinnedTime; // 置顶时间

}