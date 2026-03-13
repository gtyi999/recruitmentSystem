package com.recruitment.system.log.service;

import com.recruitment.system.common.context.TraceContextHolder;
import com.recruitment.system.log.entity.AuditLogEntity;
import com.recruitment.system.log.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void record(String bizType, String bizId, String operationType, String operationDesc,
                       String beforeData, String afterData) {
        AuditLogEntity log = new AuditLogEntity();
        log.setBizType(bizType);
        log.setBizId(bizId);
        log.setOperationType(operationType);
        log.setOperationDesc(operationDesc);
        log.setTraceId(TraceContextHolder.getTraceId());
        log.setModuleCode(bizType);
        log.setBeforeData(beforeData);
        log.setAfterData(afterData);
        auditLogRepository.save(log);
    }
}
