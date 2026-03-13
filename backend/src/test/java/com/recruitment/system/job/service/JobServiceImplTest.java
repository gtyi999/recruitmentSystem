package com.recruitment.system.job.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.job.dto.JobCreateRequest;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.job.enums.EmploymentTypeEnum;
import com.recruitment.system.job.repository.JobRepository;
import com.recruitment.system.job.repository.JobRequirementRepository;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceImplTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private JobRequirementRepository requirementRepository;

    @Mock
    private JobDomainService jobDomainService;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private OperationLogService operationLogService;

    @InjectMocks
    private JobServiceImpl jobService;

    @BeforeEach
    void setUp() {
        jobService = new JobServiceImpl(jobRepository, requirementRepository, jobDomainService,
            auditLogService, operationLogService, new ObjectMapper());
        TenantContextHolder.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContextHolder.clear();
    }

    @Test
    void shouldCreateJobSuccess() {
        JobCreateRequest request = new JobCreateRequest();
        request.setJobCode("JOB001");
        request.setJobName("Java Engineer");
        request.setDepartment("R&D");
        request.setEmploymentType(EmploymentTypeEnum.FULL_TIME);
        request.setWorkLocation("Shanghai");
        request.setHeadcount(2);
        request.setOwnerUserId("u001");
        request.setOwnerUserName("Alice");

        when(jobRepository.existsByTenantIdAndJobCodeAndDeletedFalse(1001L, "JOB001")).thenReturn(false);
        when(jobRepository.save(any(JobEntity.class))).thenAnswer(invocation -> {
            JobEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });

        Long jobId = jobService.createJob(request);

        Assertions.assertEquals(1L, jobId);
        ArgumentCaptor<JobEntity> captor = ArgumentCaptor.forClass(JobEntity.class);
        verify(jobRepository).save(captor.capture());
        Assertions.assertEquals("Java Engineer", captor.getValue().getJobName());
        verify(auditLogService).record(eq("JOB"), eq("1"), eq("CREATE"), eq("Create job"), eq(null), any());
        verify(operationLogService).record("CREATE", "JOB", "1", "SUCCESS", "Create job");
    }
}

