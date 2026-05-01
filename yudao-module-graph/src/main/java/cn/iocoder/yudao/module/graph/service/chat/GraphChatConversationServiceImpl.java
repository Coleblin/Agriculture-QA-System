package cn.iocoder.yudao.module.graph.service.chat;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.conversation.GraphChatConversationCreateMyReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.conversation.GraphChatConversationPageReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.conversation.GraphChatConversationUpdateMyReqVO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.GraphChatConversationDO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.GraphChatMessageDO;
import cn.iocoder.yudao.module.graph.dal.mysql.chat.GraphChatConversationMapper;
import cn.iocoder.yudao.module.graph.dal.mysql.chat.GraphChatMessageMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.graph.enums.ErrorCodeConstants.CHAT_CONVERSATION_NOT_EXISTS;

@Service
@Validated
@Slf4j
public class GraphChatConversationServiceImpl implements GraphChatConversationService {
    @Resource
    private GraphChatConversationMapper chatConversationMapper;

    @Resource
    private GraphChatMessageMapper chatMessageMapper;

    // ======================== 强制实时事务：新建对话 ========================
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public Long createChatConversationMy(GraphChatConversationCreateMyReqVO createReqVO, Long userId) {
        GraphChatConversationDO conversation = GraphChatConversationDO.builder()
                .userId(userId)
                .title("新对话")
                .pinned(false)
                .build();
        chatConversationMapper.insert(conversation);
        // 强制刷新到数据库
        chatConversationMapper.selectById(conversation.getId());
        return conversation.getId();
    }

    // ======================== 强制实时事务：更新对话 ========================
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void updateChatConversationMy(GraphChatConversationUpdateMyReqVO updateReqVO, Long userId) {
        GraphChatConversationDO conversation = validateChatConversationExists(updateReqVO.getId());
        if (ObjUtil.notEqual(conversation.getUserId(), userId)) {
            throw exception(CHAT_CONVERSATION_NOT_EXISTS);
        }
        GraphChatConversationDO updateObj = BeanUtils.toBean(updateReqVO, GraphChatConversationDO.class);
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

    // ======================== 强制实时事务：删除对话 ========================
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void deleteChatConversationMy(Long id, Long userId) {
        GraphChatConversationDO conversation = validateChatConversationExists(id);
        if (ObjUtil.notEqual(conversation.getUserId(), userId)) {
            throw exception(CHAT_CONVERSATION_NOT_EXISTS);
        }
        // 先删消息
        chatMessageMapper.delete(new LambdaQueryWrapperX<GraphChatMessageDO>()
                .eq(GraphChatMessageDO::getConversationId, id));
        // 再删会话
        chatConversationMapper.deleteById(id);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void deleteChatConversationMyByUnpinned(Long userId) {
        List<GraphChatConversationDO> list = chatConversationMapper.selectListByUserIdAndPinned(userId, false);
        if (CollUtil.isEmpty(list)) return;

        List<Long> ids = convertList(list, GraphChatConversationDO::getId);
        chatMessageMapper.delete(new LambdaQueryWrapperX<GraphChatMessageDO>()
                .in(GraphChatMessageDO::getConversationId, ids));
        chatConversationMapper.deleteBatchIds(ids);
    }

    @Override
    public PageResult<GraphChatConversationDO> getChatConversationPage(GraphChatConversationPageReqVO pageReqVO) {
        return chatConversationMapper.selectChatConversationPage(pageReqVO);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void deleteChatConversationByAdmin(Long id) {
        validateChatConversationExists(id);
        chatMessageMapper.delete(new LambdaQueryWrapperX<GraphChatMessageDO>()
                .eq(GraphChatMessageDO::getConversationId, id));
        chatConversationMapper.deleteById(id);
    }

    @Override
    public GraphChatConversationDO validateChatConversationExists(Long id) {
        GraphChatConversationDO conversation = chatConversationMapper.selectById(id);
        if (conversation == null) {
            throw exception(CHAT_CONVERSATION_NOT_EXISTS);
        }
        return conversation;
    }
}