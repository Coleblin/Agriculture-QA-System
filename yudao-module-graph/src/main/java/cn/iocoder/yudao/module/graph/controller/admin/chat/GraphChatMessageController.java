package cn.iocoder.yudao.module.graph.controller.admin.chat;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.GraphChatMessagePageReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.GraphChatMessageRespVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.GraphChatMessageSendReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.GraphChatMessageSendRespVO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.GraphChatConversationDO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.GraphChatMessageDO;
import cn.iocoder.yudao.module.graph.service.chat.GraphChatConversationService;
import cn.iocoder.yudao.module.graph.service.chat.GraphChatMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import org.springframework.http.codec.ServerSentEvent;

import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 知识图谱 聊天消息")
@RestController
@RequestMapping("/graph/chat/message")
@Slf4j
public class GraphChatMessageController {

    @Resource
    private GraphChatMessageService chatMessageService;

    @Resource
    private GraphChatConversationService chatConversationService;

    // ======================== 1. 发送消息（知识图谱） ========================
    @Operation(summary = "发送消息（段式）", description = "一次性返回，调用知识图谱接口")
    @PostMapping("/send")
    public CommonResult<GraphChatMessageSendRespVO> sendMessage(@Valid @RequestBody GraphChatMessageSendReqVO sendReqVO) {
        return success(chatMessageService.sendMessage(sendReqVO, getLoginUserId()));
    }

    @PostMapping(value = "/send-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> sendChatMessageStream(
            @Valid @RequestBody GraphChatMessageSendReqVO sendReqVO
    ) {
        return chatMessageService.sendStreamMessage(sendReqVO, getLoginUserId())
                .map(content -> ServerSentEvent.builder(content).build());
    }

    // ======================== 2. 获取对话消息列表 ========================
    @Operation(summary = "获得指定对话的消息列表")
    @GetMapping("/list-by-conversation-id")
    @Parameter(name = "conversationId", required = true, description = "对话编号", example = "1024")
    public CommonResult<List<GraphChatMessageRespVO>> getChatMessageListByConversationId(
            @RequestParam("conversationId") Long conversationId) {
        // 校验对话归属
        GraphChatConversationDO conversation = chatConversationService.getChatConversation(conversationId);
        if (conversation == null || ObjUtil.notEqual(conversation.getUserId(), getLoginUserId())) {
            return success(Collections.emptyList());
        }

        // 获取消息
        List<GraphChatMessageDO> messageList = chatMessageService.getChatMessageListByConversationId(conversationId);
        if (CollUtil.isEmpty(messageList)) {
            return success(Collections.emptyList());
        }

        // 转换VO
        return success(BeanUtils.toBean(messageList, GraphChatMessageRespVO.class));
    }

    // ======================== 3. 删除消息 ========================
    @Operation(summary = "删除消息")
    @DeleteMapping("/delete")
    @Parameter(name = "id", required = true, description = "消息编号", example = "1024")
    public CommonResult<Boolean> deleteChatMessage(@RequestParam("id") Long id) {
        chatMessageService.deleteChatMessage(id, getLoginUserId());
        return success(true);
    }

    @Operation(summary = "删除指定对话的所有消息")
    @DeleteMapping("/delete-by-conversation-id")
    @Parameter(name = "conversationId", required = true, description = "对话编号", example = "1024")
    public CommonResult<Boolean> deleteChatMessageByConversationId(@RequestParam("conversationId") Long conversationId) {
        chatMessageService.deleteChatMessageByConversationId(conversationId, getLoginUserId());
        return success(true);
    }

    // ======================== 4. 管理后台分页 ========================
    @GetMapping("/page")
    @Operation(summary = "获得消息分页", description = "用于【知识图谱对话管理】")
    @PreAuthorize("@ss.hasPermission('graph:chat-message:query')")
    public CommonResult<PageResult<GraphChatMessageRespVO>> getChatMessagePage(GraphChatMessagePageReqVO pageReqVO) {
        PageResult<GraphChatMessageDO> pageResult = chatMessageService.getChatMessagePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, GraphChatMessageRespVO.class));
    }

    @Operation(summary = "管理员删除消息")
    @DeleteMapping("/delete-by-admin")
    @PreAuthorize("@ss.hasPermission('graph:chat-message:delete')")
    public CommonResult<Boolean> deleteChatMessageByGraph(@RequestParam("id") Long id) {
        chatMessageService.deleteChatMessageByAdmin(id);
        return success(true);
    }

}