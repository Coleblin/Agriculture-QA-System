package cn.iocoder.yudao.module.graph.service.chat;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.AiChatMessagePageReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.AiChatMessageSendReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.AiChatMessageSendRespVO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.AiChatConversationDO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.AiChatMessageDO;
import cn.iocoder.yudao.module.graph.dal.mysql.chat.AiChatMessageMapper;
import cn.iocoder.yudao.module.graph.enums.ErrorCodeConstants;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.graph.enums.ErrorCodeConstants.CHAT_CONVERSATION_NOT_EXISTS;
import static cn.iocoder.yudao.module.graph.enums.ErrorCodeConstants.CHAT_MESSAGE_NOT_EXIST;

/**
 * 知识图谱 聊天消息 Service 实现类
 *
 * @author fansili
 */
@Service
@Slf4j
public class AiChatMessageServiceImpl implements AiChatMessageService {

    @Resource
    private AiChatMessageMapper chatMessageMapper;

    @Resource
    private AiChatConversationService chatConversationService;

    // ======================== 1. 发送消息（普通） ========================
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiChatMessageSendRespVO sendMessage(AiChatMessageSendReqVO sendReqVO, Long userId) {
        // 1. 校验对话
        AiChatConversationDO conversation = chatConversationService.validateChatConversationExists(sendReqVO.getConversationId());
        if (ObjUtil.notEqual(conversation.getUserId(), userId)) {
            throw exception(CHAT_CONVERSATION_NOT_EXISTS);
        }

        // 2. 插入用户消息
        AiChatMessageDO userMessage = createChatMessage(
                conversation.getId(), userId, "user", sendReqVO.getContent(), sendReqVO.getUseContext()
        );

        // ======================== 知识图谱问答逻辑（你自己对接 http://localhost:8080） ========================
        String kgAnswer = "【知识图谱返回答案】";
        String parsedEntity = "解析实体";
        String parsedRelation = "解析关系";
        String cypherQuery = "MATCH ... RETURN ...";
        int responseTimeMs = 120;
        // ======================== 知识图谱结束 ========================

        // 3. 插入系统回答
        AiChatMessageDO assistantMessage = createChatMessage(
                conversation.getId(), userId, "system", kgAnswer, sendReqVO.getUseContext()
        );
        // 填充知识图谱字段
        assistantMessage.setParsedEntity(parsedEntity)
                .setParsedRelation(parsedRelation)
                .setCypherQuery(cypherQuery)
                .setKgAnswer(kgAnswer)
                .setResponseTimeMs(responseTimeMs);
        chatMessageMapper.updateById(assistantMessage);

        // 4. 返回
        return new AiChatMessageSendRespVO()
                .setSend(BeanUtils.toBean(userMessage, AiChatMessageSendRespVO.Message.class))
                .setReceive(BeanUtils.toBean(assistantMessage, AiChatMessageSendRespVO.Message.class));
    }

    // ======================== 2. 发送消息（流式） ========================
    @Override
    public Flux<Object> sendChatMessageStream(AiChatMessageSendReqVO sendReqVO, Long userId) {
        // 1. 校验对话
        AiChatConversationDO conversation = chatConversationService.validateChatConversationExists(sendReqVO.getConversationId());
        if (ObjUtil.notEqual(conversation.getUserId(), userId)) {
            throw exception(CHAT_CONVERSATION_NOT_EXISTS);
        }

        // 2. 插入用户消息
        AiChatMessageDO userMessage = createChatMessage(
                conversation.getId(), userId, "user", sendReqVO.getContent(), sendReqVO.getUseContext()
        );

        // 3. 插入空的系统消息
        AiChatMessageDO assistantMessage = createChatMessage(
                conversation.getId(), userId, "system", "", sendReqVO.getUseContext()
        );

        // 流式返回
        StringBuffer contentBuffer = new StringBuffer();
        AtomicBoolean firstFlag = new AtomicBoolean(true);

        return Flux.create(emitter -> {
            try {
                // ======================== 流式知识图谱返回（模拟） ========================
                String[] answerChunks = {"我", "是", "知识图谱", "回答"};
                for (String chunk : answerChunks) {
                    contentBuffer.append(chunk);
                    emitter.next(success(new AiChatMessageSendRespVO()
                            .setSend(BeanUtils.toBean(userMessage, AiChatMessageSendRespVO.Message.class))
                            .setReceive(BeanUtils.toBean(assistantMessage, AiChatMessageSendRespVO.Message.class)
                                    .setContent(chunk))));
                }
                // ======================== 流式结束 ========================

                // 最终更新数据库
                TenantUtils.executeIgnore(() -> {
                    assistantMessage.setContent(contentBuffer.toString())
                            .setParsedEntity("流式实体")
                            .setParsedRelation("流式关系")
                            .setResponseTimeMs(150);
                    chatMessageMapper.updateById(assistantMessage);
                });

                emitter.complete();
            } catch (Exception e) {
                emitter.next(error(ErrorCodeConstants.CHAT_STREAM_ERROR));
                emitter.error(e);
            }
        }).doOnCancel(() -> {
            if (StrUtil.isEmpty(contentBuffer)) {
                TenantUtils.executeIgnore(() -> chatMessageMapper.deleteById(assistantMessage.getId()));
            }
        });
    }

    // ======================== 3. 消息查询 / 删除 ========================
    @Override
    public List<AiChatMessageDO> getChatMessageListByConversationId(Long conversationId) {
        return chatMessageMapper.selectListByConversationId(conversationId);
    }

    @Override
    public void deleteChatMessage(Long id, Long userId) {
        AiChatMessageDO message = chatMessageMapper.selectById(id);
        if (message == null || ObjUtil.notEqual(message.getUserId(), userId)) {
            throw exception(CHAT_MESSAGE_NOT_EXIST);
        }
        chatMessageMapper.deleteById(id);
    }

    @Override
    public void deleteChatMessageByConversationId(Long conversationId, Long userId) {
        List<AiChatMessageDO> messages = chatMessageMapper.selectListByConversationId(conversationId);
        if (CollUtil.isEmpty(messages) || ObjUtil.notEqual(messages.get(0).getUserId(), userId)) {
            throw exception(CHAT_MESSAGE_NOT_EXIST);
        }
        chatMessageMapper.deleteByIds(convertList(messages, AiChatMessageDO::getId));
    }

    @Override
    public void deleteChatMessageByAdmin(Long id) {
        AiChatMessageDO message = chatMessageMapper.selectById(id);
        if (message == null) {
            throw exception(CHAT_MESSAGE_NOT_EXIST);
        }
        chatMessageMapper.deleteById(id);
    }

    @Override
    public PageResult<AiChatMessageDO> getChatMessagePage(AiChatMessagePageReqVO pageReqVO) {
        return chatMessageMapper.selectPage(pageReqVO);
    }

    @Override
    public Map<Long, Integer> getChatMessageCountMap(Collection<Long> conversationIds) {
        return chatMessageMapper.selectCountMapByConversationId(conversationIds);
    }

    // ======================== 工具方法 ========================
    private AiChatMessageDO createChatMessage(Long conversationId, Long userId,
                                              String type, String content, Boolean useContext) {
        AiChatMessageDO message = (AiChatMessageDO) new AiChatMessageDO()
                .setConversationId(conversationId)
                .setUserId(userId)
                .setType(type)
                .setContent(content)
                .setUseContext(useContext)
                .setCreateTime(LocalDateTime.now());
        chatMessageMapper.insert(message);
        return message;
    }
}