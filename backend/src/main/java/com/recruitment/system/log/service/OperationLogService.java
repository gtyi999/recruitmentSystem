package com.recruitment.system.log.service;

import com.recruitment.system.common.context.TraceContextHolder;
import com.recruitment.system.common.context.UserContextHolder;
import com.recruitment.system.log.entity.OperationLogEntity;
import com.recruitment.system.log.repository.OperationLogRepository;
import org.springframework.stereotype.Service;

@Service
public class OperationLogService {

    private final OperationLogRepository operationLogRepository;

    public OperationLogService(OperationLogRepository operationLogRepository) {
        this.operationLogRepository = operationLogRepository;
    }

    public void record(String operationType, String target, String targetId, String result, String desc) {
        OperationLogEntity log = new OperationLogEntity();
        log.setOperatorId(UserContextHolder.getUserId() == null ? "system" : UserContextHolder.getUserId());
        log.setOperationType(operationType);
        log.setOperationTarget(target);
        log.setOperationTargetId(targetId);
        log.setTraceId(TraceContextHolder.getTraceId());
        log.setModuleCode(target);
        log.setOperationResult(result);
        log.setOperationDesc(desc);
        operationLogRepository.save(log);
    }
}
