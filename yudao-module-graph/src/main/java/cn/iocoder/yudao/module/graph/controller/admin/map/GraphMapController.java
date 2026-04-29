package cn.iocoder.yudao.module.graph.controller.admin.map;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.graph.controller.admin.map.vo.GraphMapRespVo;
import cn.iocoder.yudao.module.graph.service.map.GraphMapService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 实体关系图")
@RestController
@RequestMapping("/graph/map")
public class GraphMapController {

    @Resource
    private GraphMapService graphMapService;

    @GetMapping("/entity/relation")
    @Operation(summary = "查询实体关系")
    public CommonResult<GraphMapRespVo> getEntityRelation(
            @Parameter(description = "实体名称", example = "小麦")
            @RequestParam("entityName") String entityName) {
        GraphMapRespVo vo = graphMapService.getEntityRelation(entityName);
        return success(vo);
    }
}