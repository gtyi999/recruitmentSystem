CREATE TABLE IF NOT EXISTS ai_talent_profile (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    profile_status VARCHAR(32) NOT NULL,
    latest_version_no INT NOT NULL DEFAULT 0,
    confirmed_version_no INT NOT NULL DEFAULT 0,
    latest_summary VARCHAR(1000) NULL,
    created_by VARCHAR(64) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_by VARCHAR(64) NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT(1) NOT NULL DEFAULT 0,
    UNIQUE KEY uk_tp_tenant_job_deleted (tenant_id, job_id, deleted),
    INDEX idx_tp_tenant_status_deleted (tenant_id, profile_status, deleted),
    CONSTRAINT fk_tp_job_id FOREIGN KEY (job_id) REFERENCES hr_job(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI talent profile main';
