package cn.iocoder.yudao.module.graph.controller.admin.map.vo;

import lombok.Data;
import java.util.List;

// 顶层VO统一命名，与Controller返回类型对齐
@Data
public class GraphMapEntityRelationRespVO {
    // 内部类必须是public static，否则Jackson无法反序列化
    @Data
    public static class EntityRelationVo {
        private List<Object> ctx;
        private List<List<EntityBean>> entityRelation;
    }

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

    // 根节点字段（根据Django返回的JSON结构补充，示例：Django返回{ctx:[], entityRelation:[]}）
    private List<Object> ctx;
    private List<List<EntityBean>> entityRelation;
}