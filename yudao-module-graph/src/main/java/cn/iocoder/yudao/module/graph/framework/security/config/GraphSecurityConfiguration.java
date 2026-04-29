package cn.iocoder.yudao.module.graph.framework.security.config;

import cn.iocoder.yudao.framework.security.config.AuthorizeRequestsCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.web.client.RestTemplate;

/**
 * Graph 模块的 Security 配置
 */
@Configuration(value = "graphSecurityConfiguration", proxyBeanMethods = false)
public class GraphSecurityConfiguration {

    /**
     * 注入 RestTemplate（给你的实体关系接口调用用）
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    /**
     * 权限配置：放开 graph 模块的接口
     */
    @Bean
    public AuthorizeRequestsCustomizer graphAuthorizeRequestsCustomizer() {
        return new AuthorizeRequestsCustomizer() {

            @Override
            public void customize(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
                // 放行你的实体关系接口
                registry.requestMatchers("/admin-api/graph/map/**").permitAll();
            }

        };
    }

}