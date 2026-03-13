package com.recruitment.system.attendance.service;

import com.recruitment.system.attendance.enums.AttendanceStatusEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

class AttendanceRuleEngineServiceTest {

    private final AttendanceRuleEngineService ruleEngineService = new AttendanceRuleEngineService();

    @Test
    void shouldMarkLateWhenFirstInAfterGrace() {
        var result = ruleEngineService.evaluate(AttendanceRuleEngineService.AttendanceRuleInput.builder()
            .hasSchedule(true)
            .scheduledStartTime(LocalDateTime.of(2026, 3, 1, 9, 0))
            .scheduledEndTime(LocalDateTime.of(2026, 3, 1, 18, 0))
            .actualFirstInTime(LocalDateTime.of(2026, 3, 1, 9, 25))
            .actualLastOutTime(LocalDateTime.of(2026, 3, 1, 18, 30))
            .restMinutes(60)
            .graceLateMinutes(10)
            .graceEarlyLeaveMinutes(10)
            .leaveHours(BigDecimal.ZERO)
            .overtimeHours(new BigDecimal("1.5"))
            .leaveCoverShift(false)
            .baseTags(List.of())
            .build());

        Assertions.assertEquals(AttendanceStatusEnum.LATE, result.getAttendanceStatus());
        Assertions.assertEquals(15, result.getLateMinutes());
        Assertions.assertTrue(result.getAnomalyTags().contains("LATE"));
    }

    @Test
    void shouldMarkAbsentWhenNoClockAndNoLeave() {
        var result = ruleEngineService.evaluate(AttendanceRuleEngineService.AttendanceRuleInput.builder()
            .hasSchedule(true)
            .scheduledStartTime(LocalDateTime.of(2026, 3, 1, 9, 0))
            .scheduledEndTime(LocalDateTime.of(2026, 3, 1, 18, 0))
            .graceLateMinutes(10)
            .graceEarlyLeaveMinutes(10)
            .leaveHours(BigDecimal.ZERO)
            .overtimeHours(BigDecimal.ZERO)
            .leaveCoverShift(false)
            .baseTags(List.of())
            .build());

        Assertions.assertEquals(AttendanceStatusEnum.ABSENT, result.getAttendanceStatus());
        Assertions.assertTrue(result.getAnomalyTags().contains("ABSENT"));
    }

    @Test
    void shouldMarkLeaveWhenLeaveCoverShift() {
        var result = ruleEngineService.evaluate(AttendanceRuleEngineService.AttendanceRuleInput.builder()
            .hasSchedule(true)
            .scheduledStartTime(LocalDateTime.of(2026, 3, 1, 9, 0))
            .scheduledEndTime(LocalDateTime.of(2026, 3, 1, 18, 0))
            .graceLateMinutes(10)
            .graceEarlyLeaveMinutes(10)
            .leaveHours(new BigDecimal("8.00"))
            .overtimeHours(BigDecimal.ZERO)
            .leaveCoverShift(true)
            .baseTags(List.of())
            .build());

        Assertions.assertEquals(AttendanceStatusEnum.LEAVE, result.getAttendanceStatus());
    }
}

