package com.recruitment.system.interview.service;

import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.interview.enums.InterviewPlanStatusEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class InterviewPlanStateMachineTest {

    private final InterviewPlanStateMachine stateMachine = new InterviewPlanStateMachine();

    @Test
    void shouldAllowValidTransition() {
        stateMachine.validateTransition(InterviewPlanStatusEnum.PENDING_INTERVIEW, InterviewPlanStatusEnum.INTERVIEWING);
    }

    @Test
    void shouldThrowWhenInvalidTransition() {
        Assertions.assertThrows(BusinessException.class,
            () -> stateMachine.validateTransition(InterviewPlanStatusEnum.PENDING_INTERVIEW, InterviewPlanStatusEnum.EVALUATED));
    }
}

