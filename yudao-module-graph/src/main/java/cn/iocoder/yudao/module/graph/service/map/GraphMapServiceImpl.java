package cn.iocoder.yudao.module.graph.service.map;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.iocoder.yudao.module.graph.controller.admin.map.vo.GraphMapRespVo;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class GraphMapServiceImpl implements GraphMapService {

    private static final String DJANGO_API_URL = "http://127.0.0.1:8000/api/entity/search/";

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public GraphMapRespVo getEntityRelation(String entityName) {
        try {
            // ====================== 【关键】使用 Hutool 发送请求 ======================
            String url = DJANGO_API_URL + "?user_text=" + entityName;
            log.info("调用图谱接口：{}", url);

            HttpResponse response = HttpRequest.get(url)
                    .timeout(30000)
                    .execute();

            String resp = response.body();
            log.info("Python 返回：{}", resp);

            return objectMapper.readValue(resp, GraphMapRespVo.class);

        } catch (Exception e) {
            log.error("调用图谱接口失败", e);
            throw new RuntimeException("图谱接口调用失败：" + e.getMessage());
        }
    }
}