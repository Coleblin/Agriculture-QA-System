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
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    // ======================== 发送消息（同步段式） ========================
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public GraphChatMessageSendRespVO sendMessage(GraphChatMessageSendReqVO sendReqVO, Long userId) {
        // 校验 conversation 归属
        GraphChatConversationDO conversation = chatConversationService.validateChatConversationExists(sendReqVO.getConversationId());
        if (ObjUtil.notEqual(conversation.getUserId(), userId)) {
            throw exception(ErrorCodeConstants.CHAT_CONVERSATION_NOT_EXISTS);
        }

        // 保存用户消息
        GraphChatMessageDO userMessage = createChatMessage(
                conversation.getId(), userId, "user", sendReqVO.getContent(), sendReqVO.getUseContext()
        );

        // 调用 AI 接口
        AiApiResult aiResult = callAiApi(sendReqVO.getContent());
        // 保存助手消息
        GraphChatMessageDO assistantMessage = createChatMessage(
                conversation.getId(), userId, "system", aiResult.getAnswerText(), sendReqVO.getUseContext()
        );
        // 更新图谱JSON（如有）
        if (aiResult.getGraphJson() != null) {
            assistantMessage.setGraph(aiResult.getGraphJson());
            chatMessageMapper.updateById(assistantMessage);
        }

        // 还原原有VO结构，解决set方法不存在的报错
        return new GraphChatMessageSendRespVO()
                .setSend(BeanUtils.toBean(userMessage, GraphChatMessageSendRespVO.Message.class))
                .setReceive(BeanUtils.toBean(assistantMessage, GraphChatMessageSendRespVO.Message.class));
    }

    // ======================== 发送消息（流式） ========================
    @Override
    @Transactional(propagation = Propagation.NEVER)
    public Flux<String> sendStreamMessage(GraphChatMessageSendReqVO sendReqVO, Long userId) {
        // 校验 conversation 归属
        GraphChatConversationDO conversation = chatConversationService.validateChatConversationExists(sendReqVO.getConversationId());
        if (ObjUtil.notEqual(conversation.getUserId(), userId)) {
            throw exception(ErrorCodeConstants.CHAT_CONVERSATION_NOT_EXISTS);
        }

        // 保存用户消息
        createChatMessage(conversation.getId(), userId, "user", sendReqVO.getContent(), sendReqVO.getUseContext());

        // 创建临时助手消息（后续更新内容）
        GraphChatMessageDO assistantMessage = createChatMessage(
                conversation.getId(), userId, "system", "", sendReqVO.getUseContext()
        );

        // 修复StringBuffer符号解析报错，改用StringBuilder（单线程场景更高效，JDK原生支持无需额外导包）
        StringBuilder fullAnswer = new StringBuilder();
        // 修复Flux泛型不兼容报错，明确指定<String>泛型
        return Flux.<String>create(emitter -> {
            try {
                // 调用AI接口获取结果
                AiApiResult aiResult = callAiApi(sendReqVO.getContent());
                String answer = aiResult.getAnswerText();

                // 流式推送字符
                for (char c : answer.toCharArray()) {
                    emitter.next(String.valueOf(c));
                    fullAnswer.append(c);
                }

                // 批量更新助手消息完整内容
                assistantMessage.setContent(fullAnswer.toString());
                assistantMessage.setKgAnswer(fullAnswer.toString());
                assistantMessage.setGraph(aiResult.getGraphJson());
                assistantMessage.setUpdateTime(LocalDateTime.now());

                log.info("【流式消息】准备更新助手消息ID={}，内容={}", assistantMessage.getId(), fullAnswer);
                int updateCount = chatMessageMapper.updateById(assistantMessage);
                log.info("【流式消息】更新助手消息结果：ID={}，影响行数={}", assistantMessage.getId(), updateCount);

                if (updateCount <= 0) {
                    log.error("【流式消息】更新失败，受影响行数为0，消息ID={}", assistantMessage.getId());
                }

                emitter.complete();
            } catch (Exception e) {
                log.error("【流式消息】处理异常", e);
                emitter.next("AI 服务异常，请检查 Django 是否启动");
                emitter.complete();
            }
        }).doOnError(e -> log.error("【流式消息】Flux全局异常", e));
    }

    // ======================== AI接口调用 ========================
    @Data
    @AllArgsConstructor
    private static class AiApiResult {
        private String answerText;
        private String graphJson;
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

            // 解析answer字段，适配JDK17模式匹配，修复警告
            Object answerObj = data.get("answer");
            String answerText;
            if (answerObj instanceof List<?> answerList) {
                answerText = answerList.stream()
                        .map(Object::toString)
                        .collect(Collectors.joining(", "));
            } else if (answerObj != null) {
                // 修复不必要的toString()调用警告
                answerText = answerObj.toString();
            } else {
                answerText = "暂无答案";
            }

            // 解析graph字段
            Object graphObj = data.get("graph");
            String graphJson = (graphObj != null) ? JSONUtil.toJsonStr(graphObj) : null;

            return new AiApiResult(answerText, graphJson);
        } catch (Exception e) {
            log.error("AI 接口调用失败", e);
            return new AiApiResult("AI 服务异常，请检查 Django 是否启动", null);
        }
    }

    // ======================== 查询操作 ========================
    @Override
    public List<GraphChatMessageDO> getChatMessageListByConversationId(Long conversationId) {
        return chatMessageMapper.selectListByConversationId(conversationId);
    }

    @Override
    public Map<Long, Integer> getChatMessageCountMap(Collection<Long> conversationIds) {
        return chatMessageMapper.selectCountMapByConversationId(conversationIds);
    }

    @Override
    public PageResult<GraphChatMessageDO> getChatMessagePage(GraphChatMessagePageReqVO pageReqVO) {
        return chatMessageMapper.selectPage(pageReqVO);
    }

    // ======================== 删除操作 ========================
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

    // ======================== 私有辅助方法 ========================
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

        // 关键日志：打印插入前的消息信息
        log.info("【消息入库】准备插入聊天消息：{}", JSONUtil.toJsonStr(message));
        int insertCount = chatMessageMapper.insert(message); // 接收insert返回值（受影响行数）
        // 关键日志：打印插入结果
        log.info("【消息入库】插入结果：影响行数={}，消息ID={}", insertCount, message.getId());

        // 插入失败时主动抛异常，避免静默失败
        if (insertCount <= 0) {
            log.error("【消息入库】插入失败，受影响行数为0，消息：{}", JSONUtil.toJsonStr(message));
            throw new RuntimeException("插入聊天消息失败，受影响行数为0");
        }
        return message;
    }
}