package cn.iocoder.yudao.module.graph.service.chat;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.conversation.GraphChatConversationCreateMyReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.conversation.GraphChatConversationPageReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.conversation.GraphChatConversationUpdateMyReqVO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.GraphChatConversationDO;
import cn.iocoder.yudao.module.graph.dal.mysql.chat.GraphChatConversationMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.graph.enums.ErrorCodeConstants.CHAT_CONVERSATION_NOT_EXISTS;

/**
 * 知识图谱 聊天对话 Service 实现类
 *
 * @author fansili
 */
@Service
@Validated
@Slf4j
public class GraphChatConversationServiceImpl implements GraphChatConversationService {

    @Resource
    private GraphChatConversationMapper chatConversationMapper;

    // ======================== 我的对话 ========================

    @Override
    public Long createChatConversationMy(GraphChatConversationCreateMyReqVO createReqVO, Long userId) {
        GraphChatConversationDO conversation = GraphChatConversationDO.builder()
                .userId(userId)
                .title("新对话")
                .pinned(false)
                .build();

        // 插入数据库
        chatConversationMapper.insert(conversation);

        // 返回真实 ID
        return conversation.getId();
    }

    @Override
    public void updateChatConversationMy(GraphChatConversationUpdateMyReqVO updateReqVO, Long userId) {
        GraphChatConversationDO conversation = validateChatConversationExists(updateReqVO.getId());
        if (ObjUtil.notEqual(conversation.getUserId(), userId)) {
            throw exception(CHAT_CONVERSATION_NOT_EXISTS);
        }

        GraphChatConversationDO updateObj = BeanUtils.toBean(updateReqVO, GraphChatConversationDO.class);
        // 置顶时更新置顶时间
        if (Boolean.TRUE.equals(updateReqVO.getPinned())) {
            updateObj.setPinnedTime(LocalDateTime.now());
        }

        chatConversationMapper.updateById(updateObj);
    }

    @Override
    public List<GraphChatConversationDO> getChatConversationListByUserId(Long userId) {
        return chatConversationMapper.selectListByUserId(userId);
    }

    @Override
    public GraphChatConversationDO getChatConversation(Long id) {
        return chatConversationMapper.selectById(id);
    }

    @Override
    public void deleteChatConversationMy(Long id, Long userId) {
        GraphChatConversationDO conversation = validateChatConversationExists(id);
        if (ObjUtil.notEqual(conversation.getUserId(), userId)) {
            throw exception(CHAT_CONVERSATION_NOT_EXISTS);
        }
        chatConversationMapper.deleteById(id);
    }

    @Override
    public void deleteChatConversationMyByUnpinned(Long userId) {
        List<GraphChatConversationDO> list = chatConversationMapper.selectListByUserIdAndPinned(userId, false);
        if (CollUtil.isEmpty(list)) {
            return;
        }
        chatConversationMapper.deleteByIds(convertList(list, GraphChatConversationDO::getId));
    }

    // ======================== 管理后台 ========================

    @Override
    public PageResult<GraphChatConversationDO> getChatConversationPage(GraphChatConversationPageReqVO pageReqVO) {
        return chatConversationMapper.selectChatConversationPage(pageReqVO);
    }

    @Override
    public void deleteChatConversationByAdmin(Long id) {
        validateChatConversationExists(id);
        chatConversationMapper.deleteById(id);
    }

    // ======================== 工具方法 ========================

    @Override
    public GraphChatConversationDO validateChatConversationExists(Long id) {
        GraphChatConversationDO conversation = chatConversationMapper.selectById(id);
        if (conversation == null) {
            throw exception(CHAT_CONVERSATION_NOT_EXISTS);
        }
        return conversation;
    }

}