package com.recruitment.system.talentprofile.controller;

import com.recruitment.system.common.exception.GlobalExceptionHandler;
import com.recruitment.system.talentprofile.service.TalentProfileConfirmationService;
import com.recruitment.system.talentprofile.service.TalentProfileGenerationService;
import com.recruitment.system.talentprofile.service.TalentProfileQueryService;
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

@WebMvcTest(controllers = TalentProfileController.class)
@Import(GlobalExceptionHandler.class)
class TalentProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TalentProfileGenerationService generationService;

    @MockBean
    private TalentProfileConfirmationService confirmationService;

    @MockBean
    private TalentProfileQueryService queryService;

    @Test
    void shouldReturnValidationErrorWhenGenerateRequestInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/ai/talent-profiles/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("SYS_400_001"));
    }
}

