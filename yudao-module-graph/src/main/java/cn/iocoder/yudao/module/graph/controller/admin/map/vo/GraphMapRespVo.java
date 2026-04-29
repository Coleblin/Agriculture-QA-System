package cn.iocoder.yudao.module.graph.controller.admin.map.vo;

import lombok.Data;
import java.util.List;

@Data
public class GraphMapRespVo {
    private List<Object> ctx;
    private List<List<EntityBean>> entityRelation;

    @Data
    public static class EntityBean {
        private Entity2Bean entity2;
        private RelBean rel;
    }

    @Data
    public static class Entity2Bean {
        private String title;
        private String url;
    }

    @Data
    public static class RelBean {
        private String type;
    }
}