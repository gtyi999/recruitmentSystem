package com.recruitment.system.resumescreening.service;

import com.recruitment.system.resumescreening.dto.ResumeScreeningTaskCreateRequest;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.entity.ResumeParseResultEntity;
import com.recruitment.system.resumescreening.entity.ResumeScreeningTaskEntity;
import com.recruitment.system.resumescreening.enums.CandidateStatusEnum;
import com.recruitment.system.resumescreening.enums.ResumeParseStatusEnum;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.resumescreening.repository.ResumeParseResultRepository;
import com.recruitment.system.resumescreening.repository.ResumeScreeningResultRepository;
import com.recruitment.system.resumescreening.repository.ResumeScreeningTaskRepository;
import com.recruitment.system.talentprofile.entity.TalentProfileEntity;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.talentprofile.enums.TalentProfileVersionStatusEnum;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumeScreeningTaskServiceImplTest {

    @Mock
    private ResumeScreeningSupportService supportService;
    @Mock
    private ResumeParseResultRepository parseResultRepository;
    @Mock
    private ResumeScreeningTaskRepository taskRepository;
    @Mock
    private ResumeScreeningResultRepository resultRepository;
    @Mock
    private CandidateRepository candidateRepository;
    @Mock
    private ResumeScreeningAsyncProcessor asyncProcessor;
    @Mock
    private ResumeScreeningTaskStateMachine taskStateMachine;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private OperationLogService operationLogService;

    @InjectMocks
    private ResumeScreeningTaskServiceImpl taskService;

    @Test
    void shouldCreateTaskSuccess() {
        ResumeScreeningTaskCreateRequest request = new ResumeScreeningTaskCreateRequest();
        request.setJobId(10L);
        request.setTalentProfileVersionId(20L);

        TalentProfileVersionEntity version = new TalentProfileVersionEntity();
        version.setId(20L);
        version.setJobId(10L);
        version.setProfileId(30L);
        version.setVersionStatus(TalentProfileVersionStatusEnum.CONFIRMED);

        TalentProfileEntity profile = new TalentProfileEntity();
        profile.setId(30L);

        ResumeParseResultEntity parseResult = new ResumeParseResultEntity();
        parseResult.setId(100L);
        parseResult.setCandidateId(200L);
        parseResult.setResumeAttachmentId(300L);
        parseResult.setParseStatus(ResumeParseStatusEnum.SUCCESS);
        parseResult.setUpdatedAt(LocalDateTime.now());

        CandidateEntity candidate = new CandidateEntity();
        candidate.setId(200L);

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getConfirmedProfileVersionOrThrow(1001L, 20L)).thenReturn(version);
        when(supportService.getTalentProfileOrThrow(1001L, 30L)).thenReturn(profile);
        when(parseResultRepository.findByTenantIdAndParseStatusAndDeletedFalse(1001L, ResumeParseStatusEnum.SUCCESS)).thenReturn(List.of(parseResult));
        when(taskRepository.save(any(ResumeScreeningTaskEntity.class))).thenAnswer(invocation -> {
            ResumeScreeningTaskEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });
        when(candidateRepository.findByTenantIdAndIdInAndDeletedFalse(any(), any())).thenReturn(List.of(candidate));
        when(supportService.writeValue(any())).thenReturn("{}");

        var vo = taskService.createTask(request);

        Assertions.assertEquals(1L, vo.getId());
        verify(asyncProcessor).processTaskAsync(1L);
        ArgumentCaptor<CandidateEntity> candidateCaptor = ArgumentCaptor.forClass(CandidateEntity.class);
        verify(candidateRepository).saveAll(org.mockito.ArgumentMatchers.argThat(list -> {
            List<CandidateEntity> candidates = (List<CandidateEntity>) list;
            return candidates.get(0).getCandidateStatus() == CandidateStatusEnum.SCREENING;
        }));
    }
}

