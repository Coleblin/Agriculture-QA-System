package cn.iocoder.yudao.module.graph.service.chat;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.conversation.GraphChatConversationCreateMyReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.conversation.GraphChatConversationPageReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.conversation.GraphChatConversationUpdateMyReqVO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.GraphChatConversationDO;

import java.util.List;

/**
 * 知识图谱 聊天对话 Service 接口
 *
 * @author fansili
 */
public interface GraphChatConversationService {

    /**
     * 创建【我的】聊天对话
     */

    Long createChatConversationMy(GraphChatConversationCreateMyReqVO createReqVO, Long userId);

    /**
     * 更新【我的】聊天对话
     */
    void updateChatConversationMy(GraphChatConversationUpdateMyReqVO updateReqVO, Long userId);

    /**
     * 获得【我的】聊天对话列表
     */
    List<GraphChatConversationDO> getChatConversationListByUserId(Long userId);

    /**
     * 获得聊天对话
     */
    GraphChatConversationDO getChatConversation(Long id);

    /**
     * 删除【我的】聊天对话
     */
    void deleteChatConversationMy(Long id, Long userId);

    /**
     * 获得聊天对话的分页列表
     */
    PageResult<GraphChatConversationDO> getChatConversationPage(GraphChatConversationPageReqVO pageReqVO);

    /**
     * 【管理员】删除聊天对话
     */
    void deleteChatConversationByAdmin(Long id);

    /**
     * 校验聊天对话是否存在
     */
    GraphChatConversationDO validateChatConversationExists(Long id);

    /**
     * 删除【我的】 + 非置顶的聊天对话
     */
    void deleteChatConversationMyByUnpinned(Long userId);

}