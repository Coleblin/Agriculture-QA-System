package cn.iocoder.yudao.module.graph.service.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.stream.Collectors;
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
import cn.iocoder.yudao.module.graph.service.auth.GraphAuthService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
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
    private GraphAuthService graphAuthService;
    @Resource
    private GraphChatMessageMapper chatMessageMapper;
    @Resource
    private GraphChatConversationService chatConversationService;

    private static final String AI_API_URL = "http://127.0.0.1:8000/api/qa/";

    // ======================== 发送消息 ========================
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public GraphChatMessageSendRespVO sendMessage(GraphChatMessageSendReqVO sendReqVO, Long userId) {
//        graphAuthService.checkVisitorChatLimit(userId);

        GraphChatConversationDO conversation = chatConversationService.validateChatConversationExists(sendReqVO.getConversationId());
        if (ObjUtil.notEqual(conversation.getUserId(), userId)) {
            throw exception(ErrorCodeConstants.CHAT_CONVERSATION_NOT_EXISTS);
        }

        GraphChatMessageDO userMessage = createChatMessage(
                conversation.getId(), userId, "user", sendReqVO.getContent(), sendReqVO.getUseContext()
        );

        AiApiResult aiResult = callAiApi(sendReqVO.getContent());

        GraphChatMessageDO assistantMessage = createChatMessage(
                conversation.getId(), userId, "system", aiResult.getAnswerText(), sendReqVO.getUseContext()
        );
        // 保存图谱数据（假设 DO 中有 graph 字段）
        assistantMessage.setGraph(aiResult.getGraphJson());
        chatMessageMapper.updateById(assistantMessage);

        return new GraphChatMessageSendRespVO()
                .setSend(BeanUtils.toBean(userMessage, GraphChatMessageSendRespVO.Message.class))
                .setReceive(BeanUtils.toBean(assistantMessage, GraphChatMessageSendRespVO.Message.class));
    }
    // ======================== 流式消息 ========================
    @Override
    @Transactional(propagation = Propagation.NEVER)
    public Flux<String> sendStreamMessage(GraphChatMessageSendReqVO sendReqVO, Long userId) {
        graphAuthService.checkVisitorChatLimit(userId);

        GraphChatConversationDO conversation = chatConversationService.validateChatConversationExists(sendReqVO.getConversationId());
        if (ObjUtil.notEqual(conversation.getUserId(), userId)) {
            throw exception(ErrorCodeConstants.CHAT_CONVERSATION_NOT_EXISTS);
        }

        createChatMessage(conversation.getId(), userId, "user", sendReqVO.getContent(), sendReqVO.getUseContext());
        GraphChatMessageDO assistantMessage = createChatMessage(
                conversation.getId(), userId, "system", "", sendReqVO.getUseContext()
        );

        StringBuffer full = new StringBuffer();

        return Flux.create(emitter -> {
            try {
                AiApiResult aiResult = callAiApi(sendReqVO.getContent());
                String answer = aiResult.getAnswerText();
                for (char c : answer.toCharArray()) {
                    emitter.next(String.valueOf(c));
                    full.append(c);
                }

                assistantMessage.setContent(full.toString());
                assistantMessage.setKgAnswer(full.toString());
                assistantMessage.setGraph(aiResult.getGraphJson());   // 保存图谱
                assistantMessage.setUpdateTime(LocalDateTime.now());
                chatMessageMapper.updateById(assistantMessage);

                emitter.complete();
            } catch (Exception e) {
                log.error("流式异常", e);
                emitter.next("AI 服务异常，请检查 Django 是否启动");
                emitter.complete();
            }
        });
    }
    // ======================== AI接口调用（解决HttpResponse资源泄漏警告） ========================
    // 定义 AI 返回结果对象（内部类或独立类）
    @Data
    @AllArgsConstructor
    private static class AiApiResult {
        private String answerText;   // 答案文本
        private String graphJson;    // 图谱 JSON 字符串
    }

    private AiApiResult callAiApi(String question) {
        try (HttpResponse response = HttpRequest.post(AI_API_URL)
                .header("Content-Type", "application/json")
                .timeout(30000)
                .body(JSONUtil.createObj().set("question", question).toString())
                .execute()) {

            String bodyStr = response.body();
            log.info("AI 返回原始结果：{}", bodyStr);
            JSONObject result = JSONUtil.parseObj(bodyStr);

            if (result.getInt("code") != 200) {
                return new AiApiResult("AI 报错：" + result.getStr("msg"), null);
            }

            JSONObject data = result.getJSONObject("data");
            if (data == null) {
                return new AiApiResult("未找到答案", null);
            }

            // 解析 answer 数组，转为逗号分隔的字符串
            Object answerObj = data.get("answer");
            String answerText;
            if (answerObj instanceof List) {
                List<?> answerList = (List<?>) answerObj;
                answerText = answerList.stream()
                        .map(Object::toString)
                        .collect(Collectors.joining(", "));
            } else if (answerObj != null) {
                answerText = answerObj.toString();
            } else {
                answerText = "暂无答案";
            }

            // 解析 graph 数组，转为 JSON 字符串（可直接存入数据库 TEXT 字段）
            Object graphObj = data.get("graph");
            String graphJson = (graphObj != null) ? JSONUtil.toJsonStr(graphObj) : null;

            return new AiApiResult(answerText, graphJson);
        } catch (Exception e) {
            log.error("AI 接口调用失败", e);
            return new AiApiResult("AI 服务异常，请检查 Django 是否启动", null);
        }
    }

    @Override
    public List<GraphChatMessageDO> getChatMessageListByConversationId(Long conversationId) {
        return chatMessageMapper.selectListByConversationId(conversationId);
    }

    // ======================== 删除消息 ========================
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void deleteChatMessage(Long id, Long userId) {
        GraphChatMessageDO message = chatMessageMapper.selectById(id);
        if (message == null || ObjUtil.notEqual(message.getUserId(), userId)) {
            throw exception(ErrorCodeConstants.CHAT_MESSAGE_NOT_EXIST);
        }
        chatMessageMapper.deleteById(id);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void deleteChatMessageByConversationId(Long conversationId, Long userId) {
        List<GraphChatMessageDO> messages = chatMessageMapper.selectListByConversationId(conversationId);
        if (CollUtil.isEmpty(messages) || ObjUtil.notEqual(messages.get(0).getUserId(), userId)) {
            throw exception(ErrorCodeConstants.CHAT_MESSAGE_NOT_EXIST);
        }
        chatMessageMapper.deleteByIds(convertList(messages, GraphChatMessageDO::getId));
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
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
        message.setUpdateTime(LocalDateTime.now());
        chatMessageMapper.insert(message);
        return message;
    }
}