package cn.iocoder.yudao.module.graph.controller.admin.auth;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.graph.controller.admin.auth.vo.GraphAuthRespVO;
import cn.iocoder.yudao.module.graph.controller.admin.auth.vo.GraphLoginReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.auth.vo.GraphRegisterReqVO;
import cn.iocoder.yudao.module.graph.service.auth.GraphAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "graph模块 - 登录/注册/游客")
@RestController
@RequestMapping("/graph/auth")
public class GraphAuthController {

    @Resource
    private GraphAuthService graphAuthService;

    @Operation(summary = "游客登录")
    @PostMapping("/visitor-login")
    public CommonResult<GraphAuthRespVO> visitorLogin() {
        return success(graphAuthService.visitorLogin());
    }

    @Operation(summary = "账号密码登录")
    @PostMapping("/login")
    public CommonResult<GraphAuthRespVO> login(@Valid @RequestBody GraphLoginReqVO reqVO) {
        return success(graphAuthService.login(reqVO));
    }

    @Operation(summary = "注册")
    @PostMapping("/register")
    public CommonResult<GraphAuthRespVO> register(@Valid @RequestBody GraphRegisterReqVO reqVO) {
        return success(graphAuthService.register(reqVO));
    }
}