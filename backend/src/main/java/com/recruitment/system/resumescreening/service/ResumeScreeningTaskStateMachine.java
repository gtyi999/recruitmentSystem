package com.recruitment.system.resumescreening.service;

import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.resumescreening.enums.ResumeScreeningErrorCode;
import com.recruitment.system.resumescreening.enums.ResumeScreeningTaskStatusEnum;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class ResumeScreeningTaskStateMachine {

    public void validateTransition(ResumeScreeningTaskStatusEnum from, ResumeScreeningTaskStatusEnum to) {
        if (from == to) {
            return;
        }
        boolean valid = switch (from) {
            case PENDING -> Set.of(ResumeScreeningTaskStatusEnum.RUNNING, ResumeScreeningTaskStatusEnum.FAILED).contains(to);
            case RUNNING -> Set.of(ResumeScreeningTaskStatusEnum.SUCCESS,
                ResumeScreeningTaskStatusEnum.FAILED,
                ResumeScreeningTaskStatusEnum.PARTIAL_SUCCESS).contains(to);
            case PARTIAL_SUCCESS, FAILED -> to == ResumeScreeningTaskStatusEnum.PENDING;
            case SUCCESS -> false;
        };

        if (!valid) {
            throw new BusinessException(ResumeScreeningErrorCode.INVALID_TASK_STATUS.code(),
                "Invalid task status transition: " + from + " -> " + to);
        }
    }
}
