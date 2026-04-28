package cn.iocoder.yudao.module.graph.service.chat;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.GraphChatMessagePageReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.GraphChatMessageSendReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.GraphChatMessageSendRespVO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.GraphChatConversationDO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.GraphChatMessageDO;
import cn.iocoder.yudao.module.graph.dal.mysql.chat.GraphChatMessageMapper;
import cn.iocoder.yudao.module.graph.enums.ErrorCodeConstants;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;

@Service
@Slf4j
public class GraphChatMessageServiceImpl implements GraphChatMessageService {

    @Resource
    private GraphChatMessageMapper chatMessageMapper;

    @Resource
    private GraphChatConversationService chatConversationService;

    private static final String AI_API_URL = "http://127.0.0.1:8000/api/qa/";


    @Override
    @Transactional(rollbackFor = Exception.class)
    public GraphChatMessageSendRespVO sendMessage(GraphChatMessageSendReqVO sendReqVO, Long userId) {
        GraphChatConversationDO conversation = chatConversationService.validateChatConversationExists(sendReqVO.getConversationId());
        if (ObjUtil.notEqual(conversation.getUserId(), userId)) {
            throw exception(ErrorCodeConstants.CHAT_CONVERSATION_NOT_EXISTS);
        }

        GraphChatMessageDO userMessage = createChatMessage(
                conversation.getId(), userId, "user", sendReqVO.getContent(), sendReqVO.getUseContext()
        );

        // 调用 AI（已修复）
        String answer = callAiApi(sendReqVO.getContent());

        GraphChatMessageDO assistantMessage = createChatMessage(
                conversation.getId(), userId, "system", answer, sendReqVO.getUseContext()
        );

        return new GraphChatMessageSendRespVO()
                .setSend(BeanUtils.toBean(userMessage, GraphChatMessageSendRespVO.Message.class))
                .setReceive(BeanUtils.toBean(assistantMessage, GraphChatMessageSendRespVO.Message.class));
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Flux<String> sendStreamMessage(GraphChatMessageSendReqVO sendReqVO, Long userId) {
        GraphChatConversationDO conversation = chatConversationService.validateChatConversationExists(sendReqVO.getConversationId());
        if (ObjUtil.notEqual(conversation.getUserId(), userId)) {
            throw exception(ErrorCodeConstants.CHAT_CONVERSATION_NOT_EXISTS);
        }

        createChatMessage(conversation.getId(), userId, "user", sendReqVO.getContent(), sendReqVO.getUseContext());
        GraphChatMessageDO assistantMessage = createChatMessage(conversation.getId(), userId, "system", "", sendReqVO.getUseContext());

        StringBuffer full = new StringBuffer();

        return Flux.create(emitter -> {
            try {
                String answer = callAiApi(sendReqVO.getContent());

                for (char c : answer.toCharArray()) {
                    emitter.next(String.valueOf(c));
                    full.append(c);
                }

                assistantMessage.setContent(full.toString());
                assistantMessage.setKgAnswer(full.toString());
                chatMessageMapper.updateById(assistantMessage);

                emitter.complete();
            } catch (Exception e) {
                log.error("流式异常", e);
                emitter.next("AI 服务异常，请检查 Django 是否启动");
                emitter.complete();
            }
        });
    }

    private String callAiApi(String question) {
        try {
            JSONObject body = new JSONObject();
            body.set("question", question);

            HttpResponse response = HttpRequest.post(AI_API_URL)
                    .header("Content-Type", "application/json")
                    .timeout(30000)
                    .body(body.toString())
                    .execute();

            String bodyStr = response.body();
            log.info("AI 返回原始结果：{}", bodyStr);
            JSONObject result = JSONUtil.parseObj(bodyStr);

            if (result.getInt("code") != 200) {
                return "AI 报错：" + result.getStr("msg");
            }

            JSONObject data = result.getJSONObject("data");
            if (data == null) {
                return "未找到答案";
            }

            Object answerObj = data.get("answer");
            if (answerObj == null) {
                return "暂无答案";
            }

            return answerObj.toString();

        } catch (Exception e) {
            log.error("AI 接口调用失败", e);
            return "AI 服务异常，请检查 Django 是否启动";
        }
    }

    @Override
    public List<GraphChatMessageDO> getChatMessageListByConversationId(Long conversationId) {
        return chatMessageMapper.selectListByConversationId(conversationId);
    }

    @Override
    public void deleteChatMessage(Long id, Long userId) {
        GraphChatMessageDO message = chatMessageMapper.selectById(id);
        if (message == null || ObjUtil.notEqual(message.getUserId(), userId)) {
            throw exception(ErrorCodeConstants.CHAT_MESSAGE_NOT_EXIST);
        }
        chatMessageMapper.deleteById(id);
    }

    @Override
    public void deleteChatMessageByConversationId(Long conversationId, Long userId) {
        List<GraphChatMessageDO> messages = chatMessageMapper.selectListByConversationId(conversationId);
        if (CollUtil.isEmpty(messages) || ObjUtil.notEqual(messages.get(0).getUserId(), userId)) {
            throw exception(ErrorCodeConstants.CHAT_MESSAGE_NOT_EXIST);
        }
        chatMessageMapper.deleteByIds(convertList(messages, GraphChatMessageDO::getId));
    }

    @Override
    public void deleteChatMessageByAdmin(Long id) {
        GraphChatMessageDO message = chatMessageMapper.selectById(id);
        if (message == null) {
            throw exception(ErrorCodeConstants.CHAT_MESSAGE_NOT_EXIST);
        }
        chatMessageMapper.deleteById(id);
    }

    @Override
    public PageResult<GraphChatMessageDO> getChatMessagePage(GraphChatMessagePageReqVO pageReqVO) {
        return chatMessageMapper.selectPage(pageReqVO);
    }

    @Override
    public Map<Long, Integer> getChatMessageCountMap(Collection<Long> conversationIds) {
        return chatMessageMapper.selectCountMapByConversationId(conversationIds);
    }

    private GraphChatMessageDO createChatMessage(Long conversationId, Long userId,
                                                 String type, String content, Boolean useContext) {
        GraphChatMessageDO message = new GraphChatMessageDO();
        message.setConversationId(conversationId);
        message.setUserId(userId);
        message.setType(type);
        message.setContent(content);
        message.setUseContext(useContext);
        message.setCreateTime(LocalDateTime.now());
        chatMessageMapper.insert(message);
        return message;
    }
}