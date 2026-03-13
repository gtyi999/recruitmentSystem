package com.recruitment.system.attendance.service;

import com.recruitment.system.attendance.enums.AttendanceStatusEnum;
import lombok.Builder;
import lombok.Data;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class AttendanceRuleEngineService {

    public AttendanceRuleResult evaluate(AttendanceRuleInput input) {
        boolean hasSchedule = Boolean.TRUE.equals(input.getHasSchedule());
        LocalDateTime scheduleStart = input.getScheduledStartTime();
        LocalDateTime scheduleEnd = input.getScheduledEndTime();
        LocalDateTime firstIn = input.getActualFirstInTime();
        LocalDateTime lastOut = input.getActualLastOutTime();

        int graceLate = input.getGraceLateMinutes() == null ? 0 : Math.max(0, input.getGraceLateMinutes());
        int graceEarly = input.getGraceEarlyLeaveMinutes() == null ? 0 : Math.max(0, input.getGraceEarlyLeaveMinutes());
        int restMinutes = input.getRestMinutes() == null ? 0 : Math.max(0, input.getRestMinutes());

        int lateMinutes = 0;
        if (hasSchedule && scheduleStart != null && firstIn != null) {
            LocalDateTime threshold = scheduleStart.plusMinutes(graceLate);
            if (firstIn.isAfter(threshold)) {
                lateMinutes = (int) Duration.between(threshold, firstIn).toMinutes();
            }
        }

        int earlyLeaveMinutes = 0;
        if (hasSchedule && scheduleEnd != null && lastOut != null) {
            LocalDateTime threshold = scheduleEnd.minusMinutes(graceEarly);
            if (lastOut.isBefore(threshold)) {
                earlyLeaveMinutes = (int) Duration.between(lastOut, threshold).toMinutes();
            }
        }

        BigDecimal workHours = BigDecimal.ZERO;
        if (firstIn != null && lastOut != null && lastOut.isAfter(firstIn)) {
            long minutes = Duration.between(firstIn, lastOut).toMinutes() - restMinutes;
            workHours = BigDecimal.valueOf(Math.max(0, minutes))
                .divide(new BigDecimal("60"), 2, RoundingMode.HALF_UP);
        }

        BigDecimal leaveHours = input.getLeaveHours() == null ? BigDecimal.ZERO : input.getLeaveHours();
        BigDecimal overtimeHours = input.getOvertimeHours() == null ? BigDecimal.ZERO : input.getOvertimeHours();
        boolean leaveCoverShift = Boolean.TRUE.equals(input.getLeaveCoverShift());

        AttendanceStatusEnum status;
        if (hasSchedule && leaveCoverShift) {
            status = AttendanceStatusEnum.LEAVE;
        } else if (hasSchedule && firstIn == null && lastOut == null) {
            status = AttendanceStatusEnum.ABSENT;
        } else if (lateMinutes > 0) {
            status = AttendanceStatusEnum.LATE;
        } else if (earlyLeaveMinutes > 0) {
            status = AttendanceStatusEnum.EARLY_LEAVE;
        } else {
            status = AttendanceStatusEnum.NORMAL;
        }

        Set<String> tags = new LinkedHashSet<>();
        if (input.getBaseTags() != null) {
            tags.addAll(input.getBaseTags());
        }
        if (status == AttendanceStatusEnum.ABSENT) {
            tags.add("ABSENT");
        }
        if (lateMinutes > 0) {
            tags.add("LATE");
        }
        if (earlyLeaveMinutes > 0) {
            tags.add("EARLY_LEAVE");
        }
        if (hasSchedule && firstIn == null) {
            tags.add("MISSING_CLOCK_IN");
        }
        if (hasSchedule && lastOut == null) {
            tags.add("MISSING_CLOCK_OUT");
        }
        if (leaveHours.compareTo(new BigDecimal("8")) >= 0) {
            tags.add("LONG_LEAVE");
        }
        if (overtimeHours.compareTo(new BigDecimal("4")) > 0) {
            tags.add("OVERTIME_HIGH");
        }

        AttendanceRuleResult result = new AttendanceRuleResult();
        result.setAttendanceStatus(status);
        result.setLateMinutes(lateMinutes);
        result.setEarlyLeaveMinutes(earlyLeaveMinutes);
        result.setWorkHours(workHours);
        result.setLeaveHours(leaveHours.setScale(2, RoundingMode.HALF_UP));
        result.setOvertimeHours(overtimeHours.setScale(2, RoundingMode.HALF_UP));
        result.setAnomalyTags(new ArrayList<>(tags));
        return result;
    }

    @Data
    @Builder
    public static class AttendanceRuleInput {

        private Boolean hasSchedule;
        private LocalDateTime scheduledStartTime;
        private LocalDateTime scheduledEndTime;
        private LocalDateTime actualFirstInTime;
        private LocalDateTime actualLastOutTime;
        private Integer restMinutes;
        private Integer graceLateMinutes;
        private Integer graceEarlyLeaveMinutes;
        private BigDecimal leaveHours;
        private BigDecimal overtimeHours;
        private Boolean leaveCoverShift;
        private List<String> baseTags;
    }

    @Data
    public static class AttendanceRuleResult {

        private AttendanceStatusEnum attendanceStatus;
        private Integer lateMinutes;
        private Integer earlyLeaveMinutes;
        private BigDecimal workHours;
        private BigDecimal leaveHours;
        private BigDecimal overtimeHours;
        private List<String> anomalyTags;
    }
}
