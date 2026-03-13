package com.recruitment.system.resumescreening.service;

import com.recruitment.system.resumescreening.dto.ResumeUploadRequest;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.entity.ResumeAttachmentEntity;
import com.recruitment.system.resumescreening.entity.ResumeParseResultEntity;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.resumescreening.repository.ResumeAttachmentRepository;
import com.recruitment.system.resumescreening.repository.ResumeParseResultRepository;
import com.recruitment.system.resumescreening.adapter.ResumeParserAdapter;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumeManagementServiceImplTest {

    @Mock
    private ResumeScreeningSupportService supportService;
    @Mock
    private CandidateRepository candidateRepository;
    @Mock
    private ResumeAttachmentRepository attachmentRepository;
    @Mock
    private ResumeParseResultRepository parseResultRepository;
    @Mock
    private ResumeParserAdapter resumeParserAdapter;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private OperationLogService operationLogService;

    @InjectMocks
    private ResumeManagementServiceImpl resumeManagementService;

    @Test
    void shouldUploadResumeSuccess() {
        ResumeUploadRequest request = new ResumeUploadRequest();
        request.setCandidateName("Alice");
        request.setFileName("alice_resume.pdf");
        request.setFileType("pdf");
        request.setRawResumeText("Java Spring 5 years");

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(candidateRepository.save(any(CandidateEntity.class))).thenAnswer(invocation -> {
            CandidateEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });
        when(attachmentRepository.save(any(ResumeAttachmentEntity.class))).thenAnswer(invocation -> {
            ResumeAttachmentEntity entity = invocation.getArgument(0);
            entity.setId(11L);
            return entity;
        });
        when(parseResultRepository.save(any(ResumeParseResultEntity.class))).thenAnswer(invocation -> {
            ResumeParseResultEntity entity = invocation.getArgument(0);
            entity.setId(21L);
            return entity;
        });

        var response = resumeManagementService.uploadResume(request);
        Assertions.assertEquals(1L, response.getCandidateId());
        Assertions.assertEquals(11L, response.getResumeAttachmentId());
        Assertions.assertEquals("PENDING", response.getParseStatus());
    }
}

