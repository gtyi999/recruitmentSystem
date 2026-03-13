package com.recruitment.system.resumescreening.service;

import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.resumescreening.enums.ResumeScreeningTaskStatusEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ResumeScreeningTaskStateMachineTest {

    private final ResumeScreeningTaskStateMachine stateMachine = new ResumeScreeningTaskStateMachine();

    @Test
    void shouldAllowPendingToRunning() {
        stateMachine.validateTransition(ResumeScreeningTaskStatusEnum.PENDING, ResumeScreeningTaskStatusEnum.RUNNING);
    }

    @Test
    void shouldAllowRunningToPartialSuccess() {
        stateMachine.validateTransition(ResumeScreeningTaskStatusEnum.RUNNING, ResumeScreeningTaskStatusEnum.PARTIAL_SUCCESS);
    }

    @Test
    void shouldAllowFailedToPendingForRetry() {
        stateMachine.validateTransition(ResumeScreeningTaskStatusEnum.FAILED, ResumeScreeningTaskStatusEnum.PENDING);
    }

    @Test
    void shouldRejectSuccessToPending() {
        Assertions.assertThrows(BusinessException.class,
            () -> stateMachine.validateTransition(ResumeScreeningTaskStatusEnum.SUCCESS, ResumeScreeningTaskStatusEnum.PENDING));
    }
}

