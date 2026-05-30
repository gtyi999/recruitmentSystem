package com.recruitment.system.attendance.controller;

import com.recruitment.system.attendance.vo.AttendanceClockRecordVO;
import com.recruitment.system.attendance.service.AttendanceService;
import com.recruitment.system.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AttendanceController.class)
@Import(GlobalExceptionHandler.class)
class AttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AttendanceService attendanceService;

    @Test
    void shouldReturnValidationErrorWhenCreateEmployeeInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/ai/attendance/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("SYS_400_001"));
    }

    @Test
    void shouldExposeClockCrudEndpoints() throws Exception {
        AttendanceClockRecordVO clock = new AttendanceClockRecordVO();
        clock.setId(10L);
        clock.setEmployeeId(1L);
        clock.setEmployeeName("Alice");
        clock.setClockTime(LocalDateTime.of(2026, 3, 11, 9, 0));
        clock.setClockType("IN");
        clock.setClockSource("APP");
        clock.setDeviceId("web-01");

        when(attendanceService.getClock(10L)).thenReturn(clock);
        when(attendanceService.updateClock(eq(10L), any())).thenReturn(clock);
        when(attendanceService.listClocks(any(), any(), eq(1L))).thenReturn(List.of(clock));

        mockMvc.perform(get("/api/v1/ai/attendance/clocks/10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("0"))
            .andExpect(jsonPath("$.data.id").value(10));

        mockMvc.perform(get("/api/v1/ai/attendance/clocks")
                .param("dateFrom", "2026-03-01")
                .param("dateTo", "2026-03-31")
                .param("employeeId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("0"))
            .andExpect(jsonPath("$.data[0].id").value(10));

        mockMvc.perform(put("/api/v1/ai/attendance/clocks/10")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "employeeId": 1,
                      "clockTime": "2026-03-11T09:00:00",
                      "clockType": "IN",
                      "clockSource": "APP",
                      "deviceId": "web-01"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("0"))
            .andExpect(jsonPath("$.data.id").value(10));

        mockMvc.perform(delete("/api/v1/ai/attendance/clocks/10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("0"));

        verify(attendanceService).getClock(10L);
        verify(attendanceService).updateClock(eq(10L), any());
        verify(attendanceService).deleteClock(10L);
    }
}
