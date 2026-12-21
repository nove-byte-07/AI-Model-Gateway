package com.agentkb.aimodelgateway.entity;

import lombok.Data;

@Data
public class ModelInfo {
    private Long id;
    private String modelName;
    private String apiUrl;
    private String apiKey;
    private Integer weight;
    // 改这里：boolean
    private Boolean enable;
    // 兜底备用模型id，熔断失败时切过去
    private Long fallbackModelId;
    // 熔断相关
    private Integer failCount;
    private boolean circuitOpen;
    private Long circuitOpenTime;

    private Integer currentWeight = 0;
}
