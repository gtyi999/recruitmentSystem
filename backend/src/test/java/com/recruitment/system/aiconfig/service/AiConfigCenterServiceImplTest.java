package com.recruitment.system.aiconfig.service;

import com.recruitment.system.aiconfig.dto.AiCapabilityConfigSaveRequest;
import com.recruitment.system.aiconfig.entity.AiCapabilityConfigEntity;
import com.recruitment.system.aiconfig.entity.AiCapabilityConfigVersionEntity;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.repository.AiCapabilityConfigRepository;
import com.recruitment.system.aiconfig.repository.AiCapabilityConfigVersionRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiConfigCenterServiceImplTest {

    @Mock
    private AiConfigSupportService supportService;
    @Mock
    private AiCapabilityConfigRepository configRepository;
    @Mock
    private AiCapabilityConfigVersionRepository versionRepository;
    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private AiConfigCenterServiceImpl service;

    @Test
    void shouldCreateConfigAndSnapshotVersion() {
        AiCapabilityConfigSaveRequest request = new AiCapabilityConfigSaveRequest();
        request.setCapabilityCode(AiCapabilityCodeEnum.EXAM_PAPER);
        request.setCapabilityName("笔试出卷");
        request.setModelName("gpt-4.1-mini");
        request.setTemperature(new BigDecimal("0.2"));
        request.setMaxTokens(1800);
        request.setMaxRetries(2);
        request.setSystemPrompt("sys");
        request.setUserPromptTemplate("user");
        request.setEnabled(true);

        AiCapabilityConfigEntity saved = new AiCapabilityConfigEntity();
        saved.setId(1L);
        saved.setCapabilityCode(AiCapabilityCodeEnum.EXAM_PAPER);
        saved.setCapabilityName("笔试出卷");
        saved.setModelName("gpt-4.1-mini");
        saved.setTemperature(new BigDecimal("0.2"));
        saved.setMaxTokens(1800);
        saved.setMaxRetries(2);
        saved.setSystemPrompt("sys");
        saved.setUserPromptTemplate("user");
        saved.setOutputSchema("{}");
        saved.setEnabled(true);
        saved.setVersionNo(1);

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(configRepository.findByTenantIdAndCapabilityCodeAndDeletedFalse(1001L, AiCapabilityCodeEnum.EXAM_PAPER))
            .thenReturn(Optional.empty());
        when(supportService.writeValue(any())).thenReturn("{}");
        when(supportService.readMap("{}")).thenReturn(java.util.Map.of());
        when(configRepository.save(any(AiCapabilityConfigEntity.class))).thenReturn(saved);

        var result = service.createConfig(request);
        Assertions.assertEquals(1L, result.getId());
        Assertions.assertEquals(1, result.getVersionNo());

        ArgumentCaptor<AiCapabilityConfigVersionEntity> captor = ArgumentCaptor.forClass(AiCapabilityConfigVersionEntity.class);
        verify(versionRepository).save(captor.capture());
        Assertions.assertEquals(1, captor.getValue().getVersionNo());
    }
}


