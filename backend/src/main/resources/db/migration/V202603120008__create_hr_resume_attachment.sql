CREATE TABLE IF NOT EXISTS hr_resume_attachment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    candidate_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_url VARCHAR(512) NULL,
    file_type VARCHAR(64) NOT NULL,
    file_size BIGINT NULL,
    upload_status VARCHAR(32) NOT NULL DEFAULT 'UPLOADED',
    raw_resume_text LONGTEXT NULL,
    created_by VARCHAR(64) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_by VARCHAR(64) NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT(1) NOT NULL DEFAULT 0,
    INDEX idx_resume_attachment_tenant_candidate_deleted (tenant_id, candidate_id, deleted),
    INDEX idx_resume_attachment_tenant_created_deleted (tenant_id, created_at, deleted),
    CONSTRAINT fk_resume_attachment_candidate_id FOREIGN KEY (candidate_id) REFERENCES hr_candidate(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Resume attachment';
