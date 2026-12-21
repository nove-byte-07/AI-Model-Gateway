package com.agentkb.aimodelgateway.mapper;

import com.agentkb.aimodelgateway.entity.ModelInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ModelInfoMapper {
    @Select("SELECT id, model_name, api_url, api_key, weight, enable, fail_count, circuit_open, circuit_open_time " +
            "FROM model_info WHERE enable = true")
    List<ModelInfo> selectEnableModelList();
}
