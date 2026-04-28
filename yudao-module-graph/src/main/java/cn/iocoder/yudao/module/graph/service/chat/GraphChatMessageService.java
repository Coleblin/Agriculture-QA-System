package cn.iocoder.yudao.module.graph.service.chat;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.GraphChatMessagePageReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.GraphChatMessageSendReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.GraphChatMessageSendRespVO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.GraphChatMessageDO;
import reactor.core.publisher.Flux;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * AI 聊天消息 Service 接口
 *
 * @author fansili
 */
public interface GraphChatMessageService {

    /**
     * 发送消息（段式）
     */
    GraphChatMessageSendRespVO sendMessage(GraphChatMessageSendReqVO sendReqVO, Long userId);

    /**
     * 发送消息（流式）
     */
    Flux<String> sendStreamMessage(GraphChatMessageSendReqVO sendReqVO, Long userId);

    /**
     * 获得指定对话的消息列表
     */
    List<GraphChatMessageDO> getChatMessageListByConversationId(Long conversationId);

    /**
     * 删除消息
     */
    void deleteChatMessage(Long id, Long userId);

    /**
     * 删除指定对话的消息
     */
    void deleteChatMessageByConversationId(Long conversationId, Long userId);

    /**
     * 【管理员】删除消息
     */
    void deleteChatMessageByAdmin(Long id);

    /**
     * 获得聊天对话的消息数量 Map
     */
    Map<Long, Integer> getChatMessageCountMap(Collection<Long> conversationIds);

    /**
     * 获得聊天消息的分页
     */
    PageResult<GraphChatMessageDO> getChatMessagePage(GraphChatMessagePageReqVO pageReqVO);

}