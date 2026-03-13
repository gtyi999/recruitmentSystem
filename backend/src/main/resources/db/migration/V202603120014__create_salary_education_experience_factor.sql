CREATE TABLE IF NOT EXISTS salary_education_experience_factor (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    education_level VARCHAR(64) NOT NULL,
    experience_min_years INT NOT NULL,
    experience_max_years INT NOT NULL,
    adjustment_percent DECIMAL(8,4) NOT NULL,
    factor_note VARCHAR(255) NULL,
    created_by VARCHAR(64) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_by VARCHAR(64) NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT(1) NOT NULL DEFAULT 0,
    UNIQUE KEY uk_salary_edu_exp_factor (tenant_id, education_level, experience_min_years, experience_max_years, deleted),
    INDEX idx_salary_edu_lookup (tenant_id, education_level, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Education and experience adjustment factor';
