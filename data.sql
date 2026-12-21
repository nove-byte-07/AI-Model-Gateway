-- 如果字段不存在才新增（如果已经加过，这条可以注释掉，避免报错）
ALTER TABLE model_info
    ADD COLUMN IF NOT EXISTS fail_count INT DEFAULT 0 COMMENT '连续失败次数',
    ADD COLUMN IF NOT EXISTS circuit_open TINYINT(1) DEFAULT 0 COMMENT '是否熔断打开，0关闭 1打开',
    ADD COLUMN IF NOT EXISTS circuit_open_time BIGINT DEFAULT NULL COMMENT '熔断开启时间戳';

-- 清空表
DELETE FROM model_info;

-- 插入两条模型配置，把密钥换成你自己真实有效的
INSERT INTO model_info (id, model_name, api_url, api_key, weight, fallback_model_id, timeout, enable, fail_count, circuit_open, circuit_open_time)
VALUES
    (1, 'DeepSeek', 'https://api.deepseek.com/chat/completions', 'sk-', 9, NULL, 30000, 1, 0, 0, NULL),
    (2, '豆包', 'https://ark.cn-beijing.volces.com/api/v3/chat/completions', 'ark-', 1, NULL, 30000, 1, 0, 0, NULL);
