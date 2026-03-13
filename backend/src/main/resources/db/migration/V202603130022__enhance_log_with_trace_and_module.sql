ALTER TABLE audit_log
    ADD COLUMN trace_id VARCHAR(64) NULL AFTER operation_desc,
    ADD COLUMN module_code VARCHAR(64) NULL AFTER trace_id;

ALTER TABLE operation_log
    ADD COLUMN trace_id VARCHAR(64) NULL AFTER operation_target_id,
    ADD COLUMN module_code VARCHAR(64) NULL AFTER trace_id;

CREATE INDEX idx_audit_tenant_trace_created ON audit_log(tenant_id, trace_id, created_at, deleted);
CREATE INDEX idx_operation_tenant_trace_created ON operation_log(tenant_id, trace_id, created_at, deleted);
