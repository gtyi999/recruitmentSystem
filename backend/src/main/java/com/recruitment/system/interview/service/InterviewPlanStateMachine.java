package com.recruitment.system.interview.service;

import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.interview.enums.InterviewErrorCode;
import com.recruitment.system.interview.enums.InterviewPlanStatusEnum;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class InterviewPlanStateMachine {

    public void validateTransition(InterviewPlanStatusEnum from, InterviewPlanStatusEnum to) {
        if (from == to) {
            return;
        }
        boolean valid = switch (from) {
            case PENDING_INTERVIEW -> to == InterviewPlanStatusEnum.INTERVIEWING;
            case INTERVIEWING -> to == InterviewPlanStatusEnum.COMPLETED;
            case COMPLETED -> to == InterviewPlanStatusEnum.PENDING_EVALUATION;
            case PENDING_EVALUATION -> to == InterviewPlanStatusEnum.EVALUATED;
            case EVALUATED -> Set.of(InterviewPlanStatusEnum.PENDING_EVALUATION, InterviewPlanStatusEnum.EVALUATED).contains(to);
        };

        if (!valid) {
            throw new BusinessException(InterviewErrorCode.INVALID_STATUS_TRANSITION.code(),
                "Invalid interview status transition: " + from + " -> " + to);
        }
    }
}
