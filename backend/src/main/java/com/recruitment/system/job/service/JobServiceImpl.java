package com.recruitment.system.job.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.common.api.PageResponse;
import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.job.dto.JobCloseRequest;
import com.recruitment.system.job.dto.JobCreateRequest;
import com.recruitment.system.job.dto.JobPageQueryRequest;
import com.recruitment.system.job.dto.JobRequirementUpdateRequest;
import com.recruitment.system.job.dto.JobUpdateRequest;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.job.entity.JobRequirementEntity;
import com.recruitment.system.job.enums.JobErrorCode;
import com.recruitment.system.job.enums.JobStatusEnum;
import com.recruitment.system.job.repository.JobRepository;
import com.recruitment.system.job.repository.JobRequirementRepository;
import com.recruitment.system.job.vo.JobDetailVO;
import com.recruitment.system.job.vo.JobListItemVO;
import com.recruitment.system.job.vo.JobRequirementVO;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class JobServiceImpl implements JobService {

    private static final String BIZ_TYPE = "JOB";

    private final JobRepository jobRepository;
    private final JobRequirementRepository requirementRepository;
    private final JobDomainService jobDomainService;
    private final AuditLogService auditLogService;
    private final OperationLogService operationLogService;
    private final ObjectMapper objectMapper;

    public JobServiceImpl(JobRepository jobRepository,
                          JobRequirementRepository requirementRepository,
                          JobDomainService jobDomainService,
                          AuditLogService auditLogService,
                          OperationLogService operationLogService,
                          ObjectMapper objectMapper) {
        this.jobRepository = jobRepository;
        this.requirementRepository = requirementRepository;
        this.jobDomainService = jobDomainService;
        this.auditLogService = auditLogService;
        this.operationLogService = operationLogService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public Long createJob(JobCreateRequest request) {
        Long tenantId = requiredTenantId();
        String jobCode = (request.getJobCode() == null || request.getJobCode().isBlank())
            ? generateJobCode()
            : request.getJobCode();
        if (jobRepository.existsByTenantIdAndJobCodeAndDeletedFalse(tenantId, jobCode)) {
            throw new BusinessException(JobErrorCode.JOB_CODE_DUPLICATED);
        }

        JobEntity job = new JobEntity();
        job.setJobCode(jobCode);
        job.setJobName(request.getJobName());
        job.setDepartment(request.getDepartment());
        job.setEmploymentType(request.getEmploymentType());
        job.setWorkLocation(request.getWorkLocation());
        job.setHeadcount(request.getHeadcount());
        job.setOwnerUserId(request.getOwnerUserId());
        job.setOwnerUserName(request.getOwnerUserName());
        job.setStatus(JobStatusEnum.DRAFT);
        JobEntity saved = jobRepository.save(job);

        auditLogService.record(BIZ_TYPE, String.valueOf(saved.getId()), "CREATE", "Create job", null, writeValue(saved));
        operationLogService.record("CREATE", BIZ_TYPE, String.valueOf(saved.getId()), "SUCCESS", "Create job");
        return saved.getId();
    }

    @Override
    @Transactional
    public void updateJob(Long jobId, JobUpdateRequest request) {
        Long tenantId = requiredTenantId();
        JobEntity job = getJobOrThrow(jobId, tenantId);
        String before = writeValue(job);

        job.setJobName(request.getJobName());
        job.setDepartment(request.getDepartment());
        job.setEmploymentType(request.getEmploymentType());
        job.setWorkLocation(request.getWorkLocation());
        job.setHeadcount(request.getHeadcount());
        job.setOwnerUserId(request.getOwnerUserId());
        job.setOwnerUserName(request.getOwnerUserName());
        jobRepository.save(job);

        auditLogService.record(BIZ_TYPE, String.valueOf(jobId), "UPDATE", "Update job", before, writeValue(job));
        operationLogService.record("UPDATE", BIZ_TYPE, String.valueOf(jobId), "SUCCESS", "Update job");
    }

    @Override
    @Transactional(readOnly = true)
    public JobDetailVO getJobDetail(Long jobId) {
        Long tenantId = requiredTenantId();
        JobEntity job = getJobOrThrow(jobId, tenantId);
        Optional<JobRequirementEntity> requirement = requirementRepository.findByJobIdAndTenantIdAndDeletedFalse(jobId, tenantId);

        JobDetailVO vo = new JobDetailVO();
        vo.setId(job.getId());
        vo.setJobCode(job.getJobCode());
        vo.setJobName(job.getJobName());
        vo.setDepartment(job.getDepartment());
        vo.setEmploymentType(job.getEmploymentType());
        vo.setWorkLocation(job.getWorkLocation());
        vo.setHeadcount(job.getHeadcount());
        vo.setOwnerUserId(job.getOwnerUserId());
        vo.setOwnerUserName(job.getOwnerUserName());
        vo.setStatus(job.getStatus());
        vo.setOnlineAt(job.getOnlineAt());
        vo.setOfflineAt(job.getOfflineAt());
        vo.setClosedAt(job.getClosedAt());
        vo.setCloseReason(job.getCloseReason());
        vo.setCreatedAt(job.getCreatedAt());
        vo.setUpdatedAt(job.getUpdatedAt());
        requirement.ifPresent(req -> vo.setRequirement(toRequirementVo(req)));
        return vo;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<JobListItemVO> pageQuery(JobPageQueryRequest request) {
        Long tenantId = requiredTenantId();
        Pageable pageable = PageRequest.of(request.getPageNo() - 1, request.getPageSize(), Sort.by(Sort.Direction.DESC, "updatedAt"));
        Specification<JobEntity> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("tenantId"), tenantId));
            predicates.add(cb.isFalse(root.get("deleted")));
            if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
                String keyword = "%" + request.getKeyword().trim() + "%";
                predicates.add(cb.or(
                    cb.like(root.get("jobName"), keyword),
                    cb.like(root.get("jobCode"), keyword)
                ));
            }
            if (request.getDepartment() != null && !request.getDepartment().isBlank()) {
                predicates.add(cb.equal(root.get("department"), request.getDepartment()));
            }
            if (request.getEmploymentType() != null) {
                predicates.add(cb.equal(root.get("employmentType"), request.getEmploymentType()));
            }
            if (request.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), request.getStatus()));
            }
            if (request.getWorkLocation() != null && !request.getWorkLocation().isBlank()) {
                predicates.add(cb.equal(root.get("workLocation"), request.getWorkLocation()));
            }
            if (request.getOwnerUserId() != null && !request.getOwnerUserId().isBlank()) {
                predicates.add(cb.equal(root.get("ownerUserId"), request.getOwnerUserId()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<JobEntity> page = jobRepository.findAll(specification, pageable);
        List<JobListItemVO> records = page.getContent().stream().map(this::toListVo).toList();
        return new PageResponse<>(page.getTotalElements(), request.getPageNo(), request.getPageSize(), records);
    }

    @Override
    @Transactional
    public void onlineJob(Long jobId) {
        Long tenantId = requiredTenantId();
        JobEntity job = getJobOrThrow(jobId, tenantId);
        boolean hasRequirement = requirementRepository.findByJobIdAndTenantIdAndDeletedFalse(jobId, tenantId).isPresent();

        jobDomainService.validateStatusTransition(job.getStatus(), JobStatusEnum.ONLINE);
        jobDomainService.validateJobCanOnline(job, hasRequirement);

        String before = writeValue(job);
        job.setStatus(JobStatusEnum.ONLINE);
        job.setOnlineAt(LocalDateTime.now());
        job.setCloseReason(null);
        jobRepository.save(job);

        auditLogService.record(BIZ_TYPE, String.valueOf(jobId), "ONLINE", "Online job", before, writeValue(job));
        operationLogService.record("ONLINE", BIZ_TYPE, String.valueOf(jobId), "SUCCESS", "Online job");
    }

    @Override
    @Transactional
    public void offlineJob(Long jobId) {
        Long tenantId = requiredTenantId();
        JobEntity job = getJobOrThrow(jobId, tenantId);

        jobDomainService.validateStatusTransition(job.getStatus(), JobStatusEnum.OFFLINE);

        String before = writeValue(job);
        job.setStatus(JobStatusEnum.OFFLINE);
        job.setOfflineAt(LocalDateTime.now());
        jobRepository.save(job);

        auditLogService.record(BIZ_TYPE, String.valueOf(jobId), "OFFLINE", "Offline job", before, writeValue(job));
        operationLogService.record("OFFLINE", BIZ_TYPE, String.valueOf(jobId), "SUCCESS", "Offline job");
    }

    @Override
    @Transactional
    public void closeJob(Long jobId, JobCloseRequest request) {
        Long tenantId = requiredTenantId();
        JobEntity job = getJobOrThrow(jobId, tenantId);

        jobDomainService.validateStatusTransition(job.getStatus(), JobStatusEnum.CLOSED);

        String before = writeValue(job);
        job.setStatus(JobStatusEnum.CLOSED);
        job.setClosedAt(LocalDateTime.now());
        job.setCloseReason(request.getReason());
        jobRepository.save(job);

        auditLogService.record(BIZ_TYPE, String.valueOf(jobId), "CLOSE", "Close job", before, writeValue(job));
        operationLogService.record("CLOSE", BIZ_TYPE, String.valueOf(jobId), "SUCCESS", "Close job");
    }

    @Override
    @Transactional
    public void updateRequirement(Long jobId, JobRequirementUpdateRequest request) {
        Long tenantId = requiredTenantId();
        getJobOrThrow(jobId, tenantId);

        jobDomainService.validateExperienceRange(request.getExperienceMinYears(), request.getExperienceMaxYears());
        jobDomainService.validateSalaryRange(request.getSalaryMin(), request.getSalaryMax());

        JobRequirementEntity requirement = requirementRepository.findByJobIdAndTenantIdAndDeletedFalse(jobId, tenantId)
            .orElseGet(JobRequirementEntity::new);
        String before = writeValue(requirement);

        requirement.setJobId(jobId);
        requirement.setEducationRequirement(request.getEducationRequirement());
        requirement.setMajorRequirement(request.getMajorRequirement());
        requirement.setExperienceMinYears(request.getExperienceMinYears());
        requirement.setExperienceMaxYears(request.getExperienceMaxYears());
        requirement.setSkillRequirements(writeValue(request.getSkillRequirements()));
        requirement.setCertificateRequirements(writeValue(request.getCertificateRequirements()));
        requirement.setSoftSkillRequirements(writeValue(request.getSoftSkillRequirements()));
        requirement.setSalaryMin(request.getSalaryMin());
        requirement.setSalaryMax(request.getSalaryMax());
        requirement.setSalaryCurrency(request.getSalaryCurrency());
        requirement.setRemark(request.getRemark());
        requirementRepository.save(requirement);

        auditLogService.record(BIZ_TYPE, String.valueOf(jobId), "UPDATE_REQUIREMENT", "Update job requirement", before,
            writeValue(requirement));
        operationLogService.record("UPDATE_REQUIREMENT", BIZ_TYPE, String.valueOf(jobId), "SUCCESS", "Update job requirement");
    }

    private Long requiredTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(JobErrorCode.JOB_TENANT_MISSING);
        }
        return tenantId;
    }

    private JobEntity getJobOrThrow(Long jobId, Long tenantId) {
        return jobRepository.findByIdAndTenantIdAndDeletedFalse(jobId, tenantId)
            .orElseThrow(() -> new BusinessException(JobErrorCode.JOB_NOT_FOUND));
    }

    private String generateJobCode() {
        return "JOB" + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now());
    }

    private JobListItemVO toListVo(JobEntity entity) {
        JobListItemVO vo = new JobListItemVO();
        vo.setId(entity.getId());
        vo.setJobCode(entity.getJobCode());
        vo.setJobName(entity.getJobName());
        vo.setDepartment(entity.getDepartment());
        vo.setEmploymentType(entity.getEmploymentType());
        vo.setWorkLocation(entity.getWorkLocation());
        vo.setHeadcount(entity.getHeadcount());
        vo.setOwnerUserId(entity.getOwnerUserId());
        vo.setOwnerUserName(entity.getOwnerUserName());
        vo.setStatus(entity.getStatus());
        vo.setOnlineAt(entity.getOnlineAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private JobRequirementVO toRequirementVo(JobRequirementEntity entity) {
        JobRequirementVO vo = new JobRequirementVO();
        vo.setEducationRequirement(entity.getEducationRequirement());
        vo.setMajorRequirement(entity.getMajorRequirement());
        vo.setExperienceMinYears(entity.getExperienceMinYears());
        vo.setExperienceMaxYears(entity.getExperienceMaxYears());
        vo.setSkillRequirements(readStringList(entity.getSkillRequirements()));
        vo.setCertificateRequirements(readStringList(entity.getCertificateRequirements()));
        vo.setSoftSkillRequirements(readStringList(entity.getSoftSkillRequirements()));
        vo.setSalaryMin(entity.getSalaryMin());
        vo.setSalaryMax(entity.getSalaryMax());
        vo.setSalaryCurrency(entity.getSalaryCurrency());
        vo.setRemark(entity.getRemark());
        return vo;
    }

    private String writeValue(Object data) {
        if (data == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize object", e);
        }
    }

    private List<String> readStringList(String raw) {
        if (raw == null || raw.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(raw, new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }
}
