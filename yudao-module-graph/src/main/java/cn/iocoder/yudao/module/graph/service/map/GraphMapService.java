package cn.iocoder.yudao.module.graph.service.map;

import cn.iocoder.yudao.module.graph.controller.admin.map.vo.GraphMapRespVo;

/**
 * 实体关系图 服务接口
 */
public interface GraphMapService {

    /**
     * 根据实体名称查询实体关系
     * @param entityName 实体名称
     * @return 实体关系数据
     */
    GraphMapRespVo getEntityRelation(String entityName);

}