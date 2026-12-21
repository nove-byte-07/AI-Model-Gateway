package com.agentkb.aimodelgateway.service;

import com.agentkb.aimodelgateway.dto.ChatRequest;
import com.agentkb.aimodelgateway.dto.ChatResponse;
import com.agentkb.aimodelgateway.entity.ModelInfo;
import com.agentkb.aimodelgateway.mapper.ModelInfoMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;


@Service
public class ModelRouteService {

    private final ModelInfoMapper modelInfoMapper;
    private final RestTemplate restTemplate;

    private List<ModelInfo> cachedModelList;
    private final ReentrantLock lock = new ReentrantLock();

    public ModelRouteService(ModelInfoMapper modelInfoMapper, RestTemplate restTemplate) {
        this.modelInfoMapper = modelInfoMapper;
        this.restTemplate = restTemplate;
    }
    @PostConstruct
    public void loadModelCache() {
        // 临时绕过数据库，先验证网关逻辑
        ModelInfo m1 = new ModelInfo();
        m1.setModelName("DeepSeek");
        m1.setApiUrl("https://api.deepseek.com/chat/completions");
        m1.setApiKey("sk-");
        m1.setWeight(2);
        m1.setEnable(true);
        m1.setCurrentWeight(0);
        m1.setFailCount(0);
        m1.setCircuitOpen(false);
        m1.setCircuitOpenTime(null);

        ModelInfo m2 = new ModelInfo();
        m2.setModelName("豆包");
        m2.setApiUrl("https://ark.cn-beijing.volces.com/api/v3/chat/completions");
        // 这里换成你火山方舟 ark 开头的密钥
        m2.setApiKey("ark-");
        m2.setWeight(1);
        m2.setEnable(true);
        m2.setCurrentWeight(0);
        m2.setFailCount(0);
        m2.setCircuitOpen(false);
        m2.setCircuitOpenTime(null);

        cachedModelList = List.of(m1, m2);

        System.out.println("===== 模型缓存加载 =====");
        System.out.println("数量：" + cachedModelList.size());
        for (ModelInfo m : cachedModelList) {
            System.out.println("模型：" + m.getModelName() + " | enable=" + m.getEnable());
        }
    }

    public void refreshModelCache() {
        lock.lock();
        try {
            cachedModelList = modelInfoMapper.selectEnableModelList();
            for (ModelInfo m : cachedModelList) {
                m.setCurrentWeight(0);
            }
        } finally {
            lock.unlock();
        }
    }

    public List<ModelInfo> getEnableModels() {
        return cachedModelList;
    }

    public ModelInfo getById(Long id) {
        if (id == null) {
            return null;
        }
        return cachedModelList.stream()
                .filter(m -> id.equals(m.getId()))
                .findFirst()
                .orElse(null);
    }

    public ModelInfo smoothWeightRoundRobin() {
        lock.lock();
        try {
            List<ModelInfo> modelList = getEnableModels();
            if (modelList.isEmpty()) {
                return null;
            }
            ModelInfo selected = null;
            int totalWeight = 0;

            for (ModelInfo model : modelList) {
                model.setCurrentWeight(model.getCurrentWeight() + model.getWeight());
                totalWeight += model.getWeight();
                if (selected == null || model.getCurrentWeight() > selected.getCurrentWeight()) {
                    selected = model;
                }
            }
            selected.setCurrentWeight(selected.getCurrentWeight() - totalWeight);
            return selected;
        } finally {
            lock.unlock();
        }
    }
    public ModelInfo chooseModel() {
        return smoothWeightRoundRobin();
    }

    public String callModel(String prompt, ModelInfo model) {
        if (model == null) {
            return "无可用模型";
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(model.getApiKey());

            ChatRequest chatRequest = new ChatRequest();
            if ("DeepSeek".equals(model.getModelName())) {
                chatRequest.setModel("deepseek-chat");
            }else if ("豆包".equals(model.getModelName())) {
                chatRequest.setModel("ep-");
            }
            chatRequest.setMessages(List.of(new ChatRequest.Message("user", prompt)));

            HttpEntity<ChatRequest> entity = new HttpEntity<>(chatRequest, headers);

            System.out.println("请求地址：" + model.getApiUrl());
            System.out.println("模型名称：" + model.getModelName());
            System.out.println("模型标识：" + chatRequest.getModel());

            ChatResponse resp = restTemplate.postForObject(model.getApiUrl(), entity, ChatResponse.class);

            if (resp != null && resp.getChoices() != null && !resp.getChoices().isEmpty()) {
                return "【" + model.getModelName() + "】：" + resp.getChoices().get(0).getMessage().getContent();
            } else {
                return "【" + model.getModelName() + "】返回为空";
            }

        } catch (ResourceAccessException e) {
            System.err.println("模型 " + model.getModelName() + " 调用异常（超时/连不上），准备降级");
            ModelInfo fallback = getById(model.getFallbackModelId());
            if (fallback != null) {
                return callModel(prompt, fallback);
            } else {
                return "主模型调用失败，无兜底模型";
            }
        } catch (Exception e) {
            System.err.println("===== 模型调用异常详情 =====");
            System.err.println("模型：" + model.getModelName());
            System.err.println("异常类型：" + e.getClass().getName());
            System.err.println("异常信息：" + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("根因：" + e.getCause().getMessage());
            }
            return "模型调用异常：" + e.getMessage();
        }
    }

    public String forward(String prompt) {
        ModelInfo targetModel = smoothWeightRoundRobin();
        if (targetModel == null) {
            return "暂无可用模型";
        }
        return callModel(prompt, targetModel);
    }
}
