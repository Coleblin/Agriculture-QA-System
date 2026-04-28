package cn.iocoder.yudao.module.graph.dal.mysql.chat;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.graph.controller.admin.chat.vo.message.GraphChatMessagePageReqVO;
import cn.iocoder.yudao.module.graph.dal.dataobject.chat.GraphChatMessageDO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Mapper
public interface GraphChatMessageMapper extends BaseMapperX<GraphChatMessageDO> {

    default List<GraphChatMessageDO> selectListByConversationId(Long conversationId) {
        return selectList(new LambdaQueryWrapperX<GraphChatMessageDO>()
                .eq(GraphChatMessageDO::getConversationId, conversationId)
                .orderByAsc(GraphChatMessageDO::getId));
    }

    default Map<Long, Integer> selectCountMapByConversationId(Collection<Long> conversationIds) {
        List<Map<String, Object>> result = selectMaps(new QueryWrapper<GraphChatMessageDO>()
                .select("COUNT(id) AS count, conversation_id AS conversationId")
                .in("conversation_id", conversationIds)
                .groupBy("conversation_id"));
        if (CollUtil.isEmpty(result)) {
            return Collections.emptyMap();
        }
        return CollectionUtils.convertMap(result,
                record -> MapUtil.getLong(record, "conversationId"),
                record -> MapUtil.getInt(record, "count"));
    }

    default PageResult<GraphChatMessageDO> selectPage(GraphChatMessagePageReqVO pageReqVO) {
        return selectPage(pageReqVO, new LambdaQueryWrapperX<GraphChatMessageDO>()
                .eqIfPresent(GraphChatMessageDO::getConversationId, pageReqVO.getConversationId())
                .eqIfPresent(GraphChatMessageDO::getUserId, pageReqVO.getUserId())
                .likeIfPresent(GraphChatMessageDO::getContent, pageReqVO.getContent())
                .betweenIfPresent(GraphChatMessageDO::getCreateTime, pageReqVO.getCreateTime())
                .orderByDesc(GraphChatMessageDO::getId));
    }

}