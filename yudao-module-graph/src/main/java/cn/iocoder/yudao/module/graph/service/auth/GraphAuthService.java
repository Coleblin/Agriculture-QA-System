package cn.iocoder.yudao.module.graph.service.auth;

import cn.iocoder.yudao.module.graph.controller.admin.auth.vo.GraphAuthRespVO;
import cn.iocoder.yudao.module.graph.controller.admin.auth.vo.GraphLoginReqVO;
import cn.iocoder.yudao.module.graph.controller.admin.auth.vo.GraphRegisterReqVO;

public interface GraphAuthService {
    GraphAuthRespVO visitorLogin();
    GraphAuthRespVO login(GraphLoginReqVO reqVO);
    GraphAuthRespVO register(GraphRegisterReqVO reqVO);
    void checkVisitorChatLimit(Long userId);
}