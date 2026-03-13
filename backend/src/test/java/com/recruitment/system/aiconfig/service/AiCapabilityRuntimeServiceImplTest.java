package com.recruitment.system.aiconfig.service;

import com.recruitment.system.aiconfig.entity.AiCapabilityConfigEntity;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.repository.AiCapabilityConfigRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiCapabilityRuntimeServiceImplTest {

    @Mock
    private AiConfigSupportService supportService;
    @Mock
    private AiCapabilityConfigRepository configRepository;

    @InjectMocks
    private AiCapabilityRuntimeServiceImpl runtimeService;

    @Test
    void shouldResolveRuntimeConfigFromTenant() {
        AiCapabilityConfigEntity entity = new AiCapabilityConfigEntity();
        entity.setCapabilityCode(AiCapabilityCodeEnum.ATTENDANCE_ANALYSIS);
        entity.setCapabilityName("考勤分析");
        entity.setModelName("gpt-4.1-mini");
        entity.setTemperature(new BigDecimal("0.20"));
        entity.setMaxTokens(1800);
        entity.setMaxRetries(3);
        entity.setSystemPrompt("sys");
        entity.setUserPromptTemplate("user");
        entity.setVersionNo(2);
        entity.setEnabled(Boolean.TRUE);

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(configRepository.findByTenantIdAndCapabilityCodeAndDeletedFalse(1001L, AiCapabilityCodeEnum.ATTENDANCE_ANALYSIS))
            .thenReturn(Optional.of(entity));

        var config = runtimeService.getRequiredConfig(AiCapabilityCodeEnum.ATTENDANCE_ANALYSIS);
        Assertions.assertEquals("gpt-4.1-mini", config.getModelName());
        Assertions.assertEquals(3, config.getMaxRetries());
        Assertions.assertEquals("2", config.getPromptVersion());
    }
}


