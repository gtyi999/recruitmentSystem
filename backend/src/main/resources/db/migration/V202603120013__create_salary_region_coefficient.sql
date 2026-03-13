CREATE TABLE IF NOT EXISTS salary_region_coefficient (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    region_code VARCHAR(64) NOT NULL,
    region_name VARCHAR(128) NOT NULL,
    low_coefficient DECIMAL(8,4) NOT NULL,
    median_coefficient DECIMAL(8,4) NOT NULL,
    high_coefficient DECIMAL(8,4) NOT NULL,
    created_by VARCHAR(64) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_by VARCHAR(64) NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT(1) NOT NULL DEFAULT 0,
    UNIQUE KEY uk_salary_region_coeff (tenant_id, region_code, deleted),
    INDEX idx_salary_region_lookup (tenant_id, region_code, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Region salary coefficient';
