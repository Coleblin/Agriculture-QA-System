package cn.iocoder.yudao.module.graph.service.token;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 知识图谱 Token 管理服务（复用 Token 核心类）
 */
@Service
@Slf4j
public class GraphTokenService {

    // Token 缓存（key：固定标识，value：token字符串；过期时间比实际Token过期时间短1分钟，避免使用过期Token）
    private final Cache<String, String> tokenCache = CacheBuilder.newBuilder()
            .expireAfterWrite(59, TimeUnit.MINUTES) // 假设Token有效期60分钟，缓存59分钟后过期
            .maximumSize(1) // 单Token场景，仅缓存一个
            .build();

    // 知识图谱获取Token的接口地址（从配置文件读取）
    @Value("${graph.token.url}")
    private String tokenUrl;
    // 获取Token的客户端ID（从配置文件读取）
    @Value("${graph.token.client-id}")
    private String clientId;
    // 获取Token的客户端秘钥（从配置文件读取）
    @Value("${graph.token.client-secret}")
    private String clientSecret;

    /**
     * 获取复用的Token（优先从缓存取，缓存无则重新获取）
     */
    public String getReusableToken() {
        try {
            // 1. 从缓存获取Token
            String token = tokenCache.getIfPresent("GRAPH_TOKEN");
            if (token != null) {
                return token;
            }

            // 2. 缓存无Token，调用接口获取新Token
            token = fetchNewToken();

            // 3. 将新Token存入缓存
            tokenCache.put("GRAPH_TOKEN", token);
            return token;
        } catch (Exception e) {
            log.error("获取知识图谱Token失败", e);
            throw new RuntimeException("获取知识图谱Token失败", e);
        }
    }

    /**
     * 调用接口获取新Token（根据实际知识图谱接口调整）
     */
    private String fetchNewToken() {
        // 示例：POST请求获取Token（根据实际接口调整参数/请求方式）
        try (HttpResponse response = HttpRequest.post(tokenUrl)
                .form("client_id", clientId)
                .form("client_secret", clientSecret)
                .form("grant_type", "client_credentials")
                .execute()) {
            if (!response.isOk()) {
                throw new RuntimeException("获取Token接口返回异常，状态码：" + response.getStatus());
            }
            // 解析响应（假设返回JSON：{"access_token":"xxx","expires_in":3600}）
            String respBody = response.body();
            // 此处可使用FastJSON/Jackson解析，示例简化处理
            return respBody.split("\"access_token\":\"")[1].split("\"")[0];
        } catch (Exception e) {
            log.error("调用Token接口失败", e);
            throw new RuntimeException("调用Token接口失败", e);
        }
    }

    /**
     * 主动刷新Token（可选，比如管理员手动触发）
     */
    public void refreshToken() {
        tokenCache.invalidate("GRAPH_TOKEN"); // 清除缓存
        getReusableToken(); // 重新获取并缓存
    }
}