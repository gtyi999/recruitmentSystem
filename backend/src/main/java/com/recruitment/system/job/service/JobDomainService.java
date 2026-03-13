package com.recruitment.system.job.service;

import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.job.enums.JobErrorCode;
import com.recruitment.system.job.enums.JobStatusEnum;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Set;

@Service
public class JobDomainService {

    public void validateStatusTransition(JobStatusEnum from, JobStatusEnum to) {
        if (from == to) {
            return;
        }
        boolean valid = switch (from) {
            case DRAFT -> Set.of(JobStatusEnum.ONLINE, JobStatusEnum.CLOSED).contains(to);
            case ONLINE -> Set.of(JobStatusEnum.OFFLINE, JobStatusEnum.CLOSED).contains(to);
            case OFFLINE -> Set.of(JobStatusEnum.ONLINE, JobStatusEnum.CLOSED).contains(to);
            case CLOSED -> false;
        };
        if (!valid) {
            throw new BusinessException(JobErrorCode.JOB_INVALID_STATUS_TRANSITION);
        }
    }

    public void validateExperienceRange(Integer minYears, Integer maxYears) {
        if (minYears != null && maxYears != null && minYears > maxYears) {
            throw new BusinessException(JobErrorCode.JOB_INVALID_EXPERIENCE_RANGE);
        }
    }

    public void validateSalaryRange(BigDecimal min, BigDecimal max) {
        if (min != null && max != null && min.compareTo(max) > 0) {
            throw new BusinessException(JobErrorCode.JOB_INVALID_SALARY_RANGE);
        }
    }

    public void validateJobCanOnline(JobEntity job, boolean hasRequirement) {
        if (job.getHeadcount() == null || job.getHeadcount() <= 0 || !hasRequirement) {
            throw new BusinessException(JobErrorCode.JOB_INVALID_STATUS_TRANSITION);
        }
    }
}
