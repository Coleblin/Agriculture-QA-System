package cn.iocoder.yudao.module.graph.framework.config;

import cn.iocoder.yudao.module.graph.framework.interceptor.GraphTokenInterceptor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class GraphWebMvcConfig implements WebMvcConfigurer {

    @Resource
    private GraphTokenInterceptor graphTokenInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(graphTokenInterceptor)
                .addPathPatterns("/graph/**")       // 拦截 Graph 模块所有请求
                .excludePathPatterns("/graph/auth/**"); // 放行登录/注册/游客登录
    }
}