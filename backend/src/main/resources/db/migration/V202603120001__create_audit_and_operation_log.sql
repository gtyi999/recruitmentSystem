CREATE TABLE IF NOT EXISTS audit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    biz_type VARCHAR(64) NOT NULL,
    biz_id VARCHAR(64) NOT NULL,
    operation_type VARCHAR(64) NOT NULL,
    operation_desc VARCHAR(512) NULL,
    before_data JSON NULL,
    after_data JSON NULL,
    created_by VARCHAR(64) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_by VARCHAR(64) NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT(1) NOT NULL DEFAULT 0,
    INDEX idx_audit_tenant_biz (tenant_id, biz_type, biz_id, deleted),
    INDEX idx_audit_tenant_created_at (tenant_id, created_at, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Audit log';

CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    operator_id VARCHAR(64) NOT NULL,
    operation_type VARCHAR(64) NOT NULL,
    operation_target VARCHAR(128) NOT NULL,
    operation_target_id VARCHAR(64) NOT NULL,
    operation_result VARCHAR(32) NOT NULL,
    operation_desc VARCHAR(512) NULL,
    created_by VARCHAR(64) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_by VARCHAR(64) NOT NULL,
    updated_at DATETIME NOT NULL,
    deleted TINYINT(1) NOT NULL DEFAULT 0,
    INDEX idx_operation_tenant_target (tenant_id, operation_target, operation_target_id, deleted),
    INDEX idx_operation_tenant_created_at (tenant_id, created_at, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Operation log';
