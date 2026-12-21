package com.agentkb.aimodelgateway.service;

import com.agentkb.aimodelgateway.entity.ModelInfo;
import com.agentkb.aimodelgateway.mapper.ModelInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ModelInfoService {
    @Autowired
    private ModelInfoMapper modelInfoMapper;

    public List<ModelInfo> listEnableModel() {
        return modelInfoMapper.selectEnableModelList();
    }
}
