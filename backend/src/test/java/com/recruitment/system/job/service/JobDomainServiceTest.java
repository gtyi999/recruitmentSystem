package com.recruitment.system.job.service;

import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.job.enums.JobStatusEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

class JobDomainServiceTest {

    private final JobDomainService jobDomainService = new JobDomainService();

    @Test
    void shouldAllowValidStatusTransition() {
        jobDomainService.validateStatusTransition(JobStatusEnum.DRAFT, JobStatusEnum.ONLINE);
    }

    @Test
    void shouldRejectInvalidStatusTransition() {
        Assertions.assertThrows(BusinessException.class,
            () -> jobDomainService.validateStatusTransition(JobStatusEnum.CLOSED, JobStatusEnum.ONLINE));
    }

    @Test
    void shouldRejectInvalidSalaryRange() {
        Assertions.assertThrows(BusinessException.class,
            () -> jobDomainService.validateSalaryRange(new BigDecimal("20000"), new BigDecimal("10000")));
    }

    @Test
    void shouldRejectOnlineWithoutRequirement() {
        JobEntity entity = new JobEntity();
        entity.setStatus(JobStatusEnum.DRAFT);
        entity.setHeadcount(1);
        Assertions.assertThrows(BusinessException.class,
            () -> jobDomainService.validateJobCanOnline(entity, false));
    }
}

