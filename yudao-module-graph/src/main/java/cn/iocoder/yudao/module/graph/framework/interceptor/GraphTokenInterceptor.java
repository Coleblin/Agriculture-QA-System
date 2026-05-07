package cn.iocoder.yudao.module.graph.framework.interceptor;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class GraphTokenInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 1. 放行 Graph 自己的登录/注册/游客登录接口
        String uri = request.getRequestURI();
        if (uri.contains("/graph/auth/")) {
            return true;
        }

        // 2. 🔴 核心：直接用芋道主系统的 Security 工具类校验 Token 并获取用户
        // 这个工具类会自动从请求头的 Authorization 中取 Bearer Token 校验
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw new ServiceException(401, "未登录，请先登录");
        }

        // 3. 将用户 ID 存到 Request 上下文，后续 Controller/Service 直接用
        request.setAttribute("userId", userId);
        return true;
    }
}