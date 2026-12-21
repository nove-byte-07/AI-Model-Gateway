CREATE TABLE IF NOT EXISTS model_info (
                                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                          model_name VARCHAR(100),
    api_url VARCHAR(500),
    api_key VARCHAR(500),
    weight INT DEFAULT 1,
    fallback_model_id BIGINT NULL,
    timeout INT DEFAULT 30000,
    enable BOOLEAN DEFAULT true,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );
