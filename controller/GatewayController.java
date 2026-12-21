package com.agentkb.aimodelgateway.controller;

import com.agentkb.aimodelgateway.entity.ModelInfo;
import com.agentkb.aimodelgateway.service.ModelRouteService;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/")
public class GatewayController {

    private final ModelRouteService modelRouteService;
    private final RestTemplate restTemplate;

    public GatewayController(ModelRouteService modelRouteService, RestTemplate restTemplate) {
        this.modelRouteService = modelRouteService;
        this.restTemplate = restTemplate;
    }

    @PostMapping("/route-chat")
    public Object routeChat(@RequestBody Map<String, String> body) {
        String prompt = body.get("prompt");

        if (prompt == null || prompt.isBlank()) {
            return Map.of("code", 400, "msg", "prompt 不能为空");
        }

        List<ModelInfo> cachedModelList = modelRouteService.getEnableModels();
        int maxTry = cachedModelList.size();

        for (int i = 0; i < maxTry; i++) {
            ModelInfo model = modelRouteService.smoothWeightRoundRobin();
            if (model == null || model.isCircuitOpen()) {
                continue;
            }

            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", "Bearer " + model.getApiKey());
                Map<String, Object> reqBody = new HashMap<>();
                List<Map<String, String>> messages = new ArrayList<>();
                messages.add(Map.of("role", "user", "content", prompt));

                if ("豆包".equals(model.getModelName())) {
                    // 这里一定要换成你自己的 ep 接入点 ID！
                    reqBody.put("model", "ep-20260907182746-nxkfs");
                    reqBody.put("messages", messages);
                } else {
                    reqBody.put("model", "deepseek-chat");
                    reqBody.put("messages", messages);
                }


                HttpEntity<Map<String, Object>> request = new HttpEntity<>(reqBody, headers);
                Object resp = restTemplate.postForObject(model.getApiUrl(), request, Object.class);

                model.setFailCount(0);

                return Map.of(
                        "code", 200,
                        "data", resp,
                        "selectedModel", model.getModelName()
                );

            } catch (Exception e) {
                System.out.println("【" + model.getModelName() + "】调用异常：" + e.getMessage());

                model.setFailCount(model.getFailCount() + 1);

                if (model.getFailCount() >= 3) {
                    model.setCircuitOpen(true);
                    System.out.println("模型【" + model.getModelName() + "】熔断开启");
                }
            }
        }

        return Map.of("code", 500, "msg", "所有模型调用失败，暂无可用服务");
    }
}
