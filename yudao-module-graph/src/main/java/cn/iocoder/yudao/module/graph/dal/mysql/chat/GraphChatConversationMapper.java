package cn.iocoder.yudao.module.graph.dal.mysql.chat;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.conversation.GraphChatConversationPageReqVO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.GraphChatConversationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GraphChatConversationMapper extends BaseMapperX<GraphChatConversationDO> {

    default List<GraphChatConversationDO> selectListByUserId(Long userId) {
        return selectList(GraphChatConversationDO::getUserId, userId);
    }

    default List<GraphChatConversationDO> selectListByUserIdAndPinned(Long userId, boolean pinned) {
        return selectList(new LambdaQueryWrapperX<GraphChatConversationDO>()
                .eq(GraphChatConversationDO::getUserId, userId)
                .eq(GraphChatConversationDO::getPinned, pinned));
    }

    default PageResult<GraphChatConversationDO> selectChatConversationPage(GraphChatConversationPageReqVO pageReqVO) {
        return selectPage(pageReqVO, new LambdaQueryWrapperX<GraphChatConversationDO>()
                .eqIfPresent(GraphChatConversationDO::getUserId, pageReqVO.getUserId())
                .likeIfPresent(GraphChatConversationDO::getTitle, pageReqVO.getTitle())
                .betweenIfPresent(GraphChatConversationDO::getCreateTime, pageReqVO.getCreateTime())
                .orderByDesc(GraphChatConversationDO::getId));
    }

}