package com.recruitment.system.resumescreening.controller;

import com.recruitment.system.common.exception.GlobalExceptionHandler;
import com.recruitment.system.resumescreening.service.ResumeScreeningResultService;
import com.recruitment.system.resumescreening.service.ResumeScreeningTaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ResumeScreeningController.class)
@Import(GlobalExceptionHandler.class)
class ResumeScreeningControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ResumeScreeningTaskService taskService;

    @MockBean
    private ResumeScreeningResultService resultService;

    @Test
    void shouldReturnValidationErrorWhenCreateTaskInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/ai/resume-screening/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("SYS_400_001"));
    }
}

