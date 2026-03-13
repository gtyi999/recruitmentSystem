package com.recruitment.system.resumescreening.service;

import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.resumescreening.dto.ResumeScreeningTaskCreateRequest;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.entity.ResumeParseResultEntity;
import com.recruitment.system.resumescreening.entity.ResumeScreeningResultEntity;
import com.recruitment.system.resumescreening.entity.ResumeScreeningTaskEntity;
import com.recruitment.system.resumescreening.enums.CandidateStatusEnum;
import com.recruitment.system.resumescreening.enums.HrMarkStatusEnum;
import com.recruitment.system.resumescreening.enums.ResumeParseStatusEnum;
import com.recruitment.system.resumescreening.enums.ResumeScreeningErrorCode;
import com.recruitment.system.resumescreening.enums.ResumeScreeningResultStatusEnum;
import com.recruitment.system.resumescreening.enums.ResumeScreeningTaskStatusEnum;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.resumescreening.repository.ResumeParseResultRepository;
import com.recruitment.system.resumescreening.repository.ResumeScreeningResultRepository;
import com.recruitment.system.resumescreening.repository.ResumeScreeningTaskRepository;
import com.recruitment.system.resumescreening.vo.ResumeScreeningTaskVO;
import com.recruitment.system.talentprofile.entity.TalentProfileEntity;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ResumeScreeningTaskServiceImpl implements ResumeScreeningTaskService {

    private static final String BIZ_TYPE = "RESUME_SCREENING";

    private final ResumeScreeningSupportService supportService;
    private final ResumeParseResultRepository parseResultRepository;
    private final ResumeScreeningTaskRepository taskRepository;
    private final ResumeScreeningResultRepository resultRepository;
    private final CandidateRepository candidateRepository;
    private final ResumeScreeningAsyncProcessor asyncProcessor;
    private final ResumeScreeningTaskStateMachine taskStateMachine;
    private final AuditLogService auditLogService;
    private final OperationLogService operationLogService;

    public ResumeScreeningTaskServiceImpl(ResumeScreeningSupportService supportService,
                                          ResumeParseResultRepository parseResultRepository,
                                          ResumeScreeningTaskRepository taskRepository,
                                          ResumeScreeningResultRepository resultRepository,
                                          CandidateRepository candidateRepository,
                                          ResumeScreeningAsyncProcessor asyncProcessor,
                                          ResumeScreeningTaskStateMachine taskStateMachine,
                                          AuditLogService auditLogService,
                                          OperationLogService operationLogService) {
        this.supportService = supportService;
        this.parseResultRepository = parseResultRepository;
        this.taskRepository = taskRepository;
        this.resultRepository = resultRepository;
        this.candidateRepository = candidateRepository;
        this.asyncProcessor = asyncProcessor;
        this.taskStateMachine = taskStateMachine;
        this.auditLogService = auditLogService;
        this.operationLogService = operationLogService;
    }

    @Override
    @Transactional
    public ResumeScreeningTaskVO createTask(ResumeScreeningTaskCreateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        TalentProfileVersionEntity profileVersion = supportService.getConfirmedProfileVersionOrThrow(tenantId, request.getTalentProfileVersionId());
        TalentProfileEntity profile = supportService.getTalentProfileOrThrow(tenantId, profileVersion.getProfileId());

        if (!Objects.equals(profileVersion.getJobId(), request.getJobId())) {
            throw new BusinessException(ResumeScreeningErrorCode.INVALID_REQUEST.code(),
                "jobId does not match talent profile version");
        }

        List<ResumeParseResultEntity> parseResults = loadParseResults(tenantId, request.getCandidateIds());
        if (parseResults.isEmpty()) {
            throw new BusinessException(ResumeScreeningErrorCode.INVALID_REQUEST.code(),
                "No parsed resumes found for screening");
        }

        ResumeScreeningTaskEntity task = new ResumeScreeningTaskEntity();
        task.setTaskName(request.getTaskName() == null || request.getTaskName().isBlank()
            ? "Screening_" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now())
            : request.getTaskName());
        task.setJobId(request.getJobId());
        task.setTalentProfileId(profile.getId());
        task.setTalentProfileVersionId(profileVersion.getId());
        task.setTaskStatus(ResumeScreeningTaskStatusEnum.PENDING);
        task.setTotalCount(parseResults.size());
        task.setSuccessCount(0);
        task.setFailedCount(0);
        task.setProgressPercent(0);
        task.setRetryCount(0);
        Map<String, Object> filter = new HashMap<>();
        filter.put("candidateIds", request.getCandidateIds() == null ? List.of() : request.getCandidateIds());
        filter.put("model", request.getModel());
        filter.put("temperature", request.getTemperature());
        filter.put("maxTokens", request.getMaxTokens());
        task.setFilterJson(supportService.writeValue(filter));
        ResumeScreeningTaskEntity savedTask = taskRepository.save(task);

        List<ResumeScreeningResultEntity> resultEntities = parseResults.stream().map(parse -> {
            ResumeScreeningResultEntity entity = new ResumeScreeningResultEntity();
            entity.setScreeningTaskId(savedTask.getId());
            entity.setCandidateId(parse.getCandidateId());
            entity.setResumeAttachmentId(parse.getResumeAttachmentId());
            entity.setResumeParseResultId(parse.getId());
            entity.setResultStatus(ResumeScreeningResultStatusEnum.PENDING);
            entity.setHrMarkStatus(HrMarkStatusEnum.UNMARKED);
            entity.setAiRetryCount(0);
            return entity;
        }).toList();
        resultRepository.saveAll(resultEntities);

        List<Long> candidateIds = parseResults.stream().map(ResumeParseResultEntity::getCandidateId).distinct().toList();
        List<CandidateEntity> candidates = candidateRepository.findByTenantIdAndIdInAndDeletedFalse(tenantId, candidateIds);
        candidates.forEach(item -> item.setCandidateStatus(CandidateStatusEnum.SCREENING));
        candidateRepository.saveAll(candidates);

        auditLogService.record(BIZ_TYPE, String.valueOf(savedTask.getId()), "CREATE_TASK",
            "Create resume screening task", null, supportService.writeValue(savedTask));
        operationLogService.record("CREATE_TASK", BIZ_TYPE, String.valueOf(savedTask.getId()), "SUCCESS", "Create resume screening task");

        asyncProcessor.processTaskAsync(savedTask.getId());
        return toTaskVO(savedTask);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeScreeningTaskVO getTask(Long taskId) {
        Long tenantId = supportService.requiredTenantId();
        return toTaskVO(supportService.getTaskOrThrow(tenantId, taskId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResumeScreeningTaskVO> listTasks() {
        Long tenantId = supportService.requiredTenantId();
        return taskRepository.findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(tenantId).stream().map(this::toTaskVO).toList();
    }

    @Override
    @Transactional
    public ResumeScreeningTaskVO retryTask(Long taskId) {
        Long tenantId = supportService.requiredTenantId();
        ResumeScreeningTaskEntity task = supportService.getTaskOrThrow(tenantId, taskId);
        if (task.getTaskStatus() == ResumeScreeningTaskStatusEnum.RUNNING) {
            throw new BusinessException(ResumeScreeningErrorCode.INVALID_TASK_STATUS.code(), "Task is running");
        }
        taskStateMachine.validateTransition(task.getTaskStatus(), ResumeScreeningTaskStatusEnum.PENDING);

        List<ResumeScreeningResultEntity> failedResults = resultRepository
            .findByTenantIdAndScreeningTaskIdAndResultStatusAndDeletedFalse(tenantId, taskId, ResumeScreeningResultStatusEnum.FAILED);
        if (failedResults.isEmpty()) {
            throw new BusinessException(ResumeScreeningErrorCode.INVALID_TASK_STATUS.code(), "No failed results to retry");
        }

        failedResults.forEach(item -> {
            item.setResultStatus(ResumeScreeningResultStatusEnum.PENDING);
            item.setErrorCode(null);
            item.setErrorMessage(null);
            item.setCompletedAt(null);
        });
        resultRepository.saveAll(failedResults);

        task.setTaskStatus(ResumeScreeningTaskStatusEnum.PENDING);
        task.setRetryCount(task.getRetryCount() + 1);
        task.setErrorMessage(null);
        task.setEndedAt(null);
        taskRepository.save(task);

        auditLogService.record(BIZ_TYPE, String.valueOf(taskId), "RETRY_TASK",
            "Retry resume screening task", null, supportService.writeValue(Map.of("retryCount", task.getRetryCount())));
        operationLogService.record("RETRY_TASK", BIZ_TYPE, String.valueOf(taskId), "SUCCESS", "Retry resume screening task");

        asyncProcessor.processTaskAsync(taskId);
        return toTaskVO(task);
    }

    private List<ResumeParseResultEntity> loadParseResults(Long tenantId, List<Long> candidateIds) {
        List<ResumeParseResultEntity> source = (candidateIds == null || candidateIds.isEmpty())
            ? parseResultRepository.findByTenantIdAndParseStatusAndDeletedFalse(tenantId, ResumeParseStatusEnum.SUCCESS)
            : parseResultRepository.findByTenantIdAndCandidateIdInAndParseStatusAndDeletedFalse(tenantId, candidateIds, ResumeParseStatusEnum.SUCCESS);

        Map<Long, ResumeParseResultEntity> latestByCandidate = new HashMap<>();
        for (ResumeParseResultEntity item : source) {
            ResumeParseResultEntity current = latestByCandidate.get(item.getCandidateId());
            if (current == null || item.getUpdatedAt().isAfter(current.getUpdatedAt())) {
                latestByCandidate.put(item.getCandidateId(), item);
            }
        }
        return latestByCandidate.values().stream().toList();
    }

    private ResumeScreeningTaskVO toTaskVO(ResumeScreeningTaskEntity entity) {
        ResumeScreeningTaskVO vo = new ResumeScreeningTaskVO();
        vo.setId(entity.getId());
        vo.setTaskName(entity.getTaskName());
        vo.setJobId(entity.getJobId());
        vo.setTalentProfileId(entity.getTalentProfileId());
        vo.setTalentProfileVersionId(entity.getTalentProfileVersionId());
        vo.setTaskStatus(entity.getTaskStatus().name());
        vo.setTotalCount(entity.getTotalCount());
        vo.setSuccessCount(entity.getSuccessCount());
        vo.setFailedCount(entity.getFailedCount());
        vo.setProgressPercent(entity.getProgressPercent());
        vo.setRetryCount(entity.getRetryCount());
        vo.setErrorMessage(entity.getErrorMessage());
        vo.setStartedAt(entity.getStartedAt());
        vo.setEndedAt(entity.getEndedAt());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }
}
