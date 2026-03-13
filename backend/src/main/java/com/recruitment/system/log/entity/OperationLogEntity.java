package com.recruitment.system.log.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "operation_log")
public class OperationLogEntity extends BaseTenantAuditEntity {

    @Column(name = "operator_id", nullable = false, length = 64)
    private String operatorId;

    @Column(name = "operation_type", nullable = false, length = 64)
    private String operationType;

    @Column(name = "operation_target", nullable = false, length = 128)
    private String operationTarget;

    @Column(name = "operation_target_id", nullable = false, length = 64)
    private String operationTargetId;

    @Column(name = "trace_id", length = 64)
    private String traceId;

    @Column(name = "module_code", length = 64)
    private String moduleCode;

    @Column(name = "operation_result", nullable = false, length = 32)
    private String operationResult;

    @Column(name = "operation_desc", length = 512)
    private String operationDesc;
}
