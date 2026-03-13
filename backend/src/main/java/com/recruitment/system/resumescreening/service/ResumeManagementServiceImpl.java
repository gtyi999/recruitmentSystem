package com.recruitment.system.resumescreening.service;

import com.recruitment.system.common.api.PageResponse;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.resumescreening.adapter.ResumeParseCommand;
import com.recruitment.system.resumescreening.adapter.ResumeParseResult;
import com.recruitment.system.resumescreening.adapter.ResumeParserAdapter;
import com.recruitment.system.resumescreening.dto.ResumeListQueryRequest;
import com.recruitment.system.resumescreening.dto.ResumeUploadRequest;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.entity.ResumeAttachmentEntity;
import com.recruitment.system.resumescreening.entity.ResumeParseResultEntity;
import com.recruitment.system.resumescreening.enums.CandidateStatusEnum;
import com.recruitment.system.resumescreening.enums.ResumeParseStatusEnum;
import com.recruitment.system.resumescreening.enums.ResumeScreeningErrorCode;
import com.recruitment.system.resumescreening.enums.ResumeUploadStatusEnum;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.resumescreening.repository.ResumeAttachmentRepository;
import com.recruitment.system.resumescreening.repository.ResumeParseResultRepository;
import com.recruitment.system.resumescreening.vo.ResumeListItemVO;
import com.recruitment.system.resumescreening.vo.ResumeParseResultVO;
import com.recruitment.system.resumescreening.vo.ResumeUploadVO;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ResumeManagementServiceImpl implements ResumeManagementService {

    private static final String BIZ_TYPE = "RESUME";

    private final ResumeScreeningSupportService supportService;
    private final CandidateRepository candidateRepository;
    private final ResumeAttachmentRepository attachmentRepository;
    private final ResumeParseResultRepository parseResultRepository;
    private final ResumeParserAdapter resumeParserAdapter;
    private final AuditLogService auditLogService;
    private final OperationLogService operationLogService;

    public ResumeManagementServiceImpl(ResumeScreeningSupportService supportService,
                                       CandidateRepository candidateRepository,
                                       ResumeAttachmentRepository attachmentRepository,
                                       ResumeParseResultRepository parseResultRepository,
                                       ResumeParserAdapter resumeParserAdapter,
                                       AuditLogService auditLogService,
                                       OperationLogService operationLogService) {
        this.supportService = supportService;
        this.candidateRepository = candidateRepository;
        this.attachmentRepository = attachmentRepository;
        this.parseResultRepository = parseResultRepository;
        this.resumeParserAdapter = resumeParserAdapter;
        this.auditLogService = auditLogService;
        this.operationLogService = operationLogService;
    }

    @Override
    @Transactional
    public ResumeUploadVO uploadResume(ResumeUploadRequest request) {
        Long tenantId = supportService.requiredTenantId();

        CandidateEntity candidate = new CandidateEntity();
        candidate.setCandidateName(request.getCandidateName());
        candidate.setGender(request.getGender());
        candidate.setPhone(request.getPhone());
        candidate.setEmail(request.getEmail());
        candidate.setSourceChannel(request.getSourceChannel());
        candidate.setCurrentCompany(request.getCurrentCompany());
        candidate.setCurrentTitle(request.getCurrentTitle());
        candidate.setTotalWorkYears(request.getTotalWorkYears());
        candidate.setHighestEducation(request.getHighestEducation());
        candidate.setCandidateStatus(CandidateStatusEnum.NEW);
        CandidateEntity savedCandidate = candidateRepository.save(candidate);

        ResumeAttachmentEntity attachment = new ResumeAttachmentEntity();
        attachment.setCandidateId(savedCandidate.getId());
        attachment.setFileName(request.getFileName());
        attachment.setFileUrl(request.getFileUrl());
        attachment.setFileType(request.getFileType());
        attachment.setFileSize(request.getFileSize());
        attachment.setRawResumeText(request.getRawResumeText());
        attachment.setUploadStatus(ResumeUploadStatusEnum.UPLOADED);
        ResumeAttachmentEntity savedAttachment = attachmentRepository.save(attachment);

        ResumeParseResultEntity parseResult = new ResumeParseResultEntity();
        parseResult.setCandidateId(savedCandidate.getId());
        parseResult.setResumeAttachmentId(savedAttachment.getId());
        parseResult.setParseStatus(ResumeParseStatusEnum.PENDING);
        parseResult.setParseRetryCount(0);
        parseResult.setRawText(request.getRawResumeText());
        ResumeParseResultEntity savedParseResult = parseResultRepository.save(parseResult);

        auditLogService.record(BIZ_TYPE, String.valueOf(savedAttachment.getId()), "UPLOAD",
            "Upload resume", null, supportService.writeValue(request));
        operationLogService.record("UPLOAD", BIZ_TYPE, String.valueOf(savedAttachment.getId()), "SUCCESS", "Upload resume");

        ResumeUploadVO vo = new ResumeUploadVO();
        vo.setCandidateId(savedCandidate.getId());
        vo.setResumeAttachmentId(savedAttachment.getId());
        vo.setParseResultId(savedParseResult.getId());
        vo.setParseStatus(savedParseResult.getParseStatus().name());
        return vo;
    }

    @Override
    @Transactional
    public ResumeParseResultVO parseResume(Long attachmentId) {
        Long tenantId = supportService.requiredTenantId();
        ResumeAttachmentEntity attachment = supportService.getAttachmentOrThrow(tenantId, attachmentId);

        ResumeParseResultEntity parseResult = parseResultRepository
            .findByTenantIdAndResumeAttachmentIdAndDeletedFalse(tenantId, attachmentId)
            .orElseGet(() -> {
                ResumeParseResultEntity entity = new ResumeParseResultEntity();
                entity.setCandidateId(attachment.getCandidateId());
                entity.setResumeAttachmentId(attachmentId);
                entity.setParseStatus(ResumeParseStatusEnum.PENDING);
                entity.setParseRetryCount(0);
                entity.setRawText(attachment.getRawResumeText());
                return entity;
            });

        try {
            ResumeParseResult parserResult = resumeParserAdapter.parse(ResumeParseCommand.builder()
                .attachmentId(attachmentId)
                .fileName(attachment.getFileName())
                .fileType(attachment.getFileType())
                .fileUrl(attachment.getFileUrl())
                .rawResumeText(attachment.getRawResumeText())
                .build());

            parseResult.setParseStatus(ResumeParseStatusEnum.SUCCESS);
            parseResult.setParseRetryCount(parserResult.getRetryCount());
            parseResult.setRawText(parserResult.getRawText());
            parseResult.setStructuredJson(parserResult.getStructuredJson());
            parseResult.setParserName(parserResult.getParserName());
            parseResult.setParserVersion(parserResult.getParserVersion());
            parseResult.setErrorCode(null);
            parseResult.setErrorMessage(null);
            parseResult.setParsedAt(LocalDateTime.now());
            ResumeParseResultEntity saved = parseResultRepository.save(parseResult);

            attachment.setUploadStatus(ResumeUploadStatusEnum.PARSED);
            attachmentRepository.save(attachment);

            auditLogService.record(BIZ_TYPE, String.valueOf(attachmentId), "PARSE",
                "Parse resume", null, saved.getStructuredJson());
            operationLogService.record("PARSE", BIZ_TYPE, String.valueOf(attachmentId), "SUCCESS", "Parse resume success");
            return toParseResultVO(saved);
        } catch (BusinessException ex) {
            parseResult.setParseStatus(ResumeParseStatusEnum.FAILED);
            parseResult.setErrorCode(ex.getCode());
            parseResult.setErrorMessage(ex.getMessage());
            parseResult.setParsedAt(LocalDateTime.now());
            parseResultRepository.save(parseResult);

            attachment.setUploadStatus(ResumeUploadStatusEnum.PARSE_FAILED);
            attachmentRepository.save(attachment);
            operationLogService.record("PARSE", BIZ_TYPE, String.valueOf(attachmentId), "FAILED", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            parseResult.setParseStatus(ResumeParseStatusEnum.FAILED);
            parseResult.setErrorCode(ResumeScreeningErrorCode.RESUME_PARSE_FAILED.code());
            parseResult.setErrorMessage(ex.getMessage());
            parseResult.setParsedAt(LocalDateTime.now());
            parseResultRepository.save(parseResult);

            attachment.setUploadStatus(ResumeUploadStatusEnum.PARSE_FAILED);
            attachmentRepository.save(attachment);
            operationLogService.record("PARSE", BIZ_TYPE, String.valueOf(attachmentId), "FAILED", ex.getMessage());
            throw new BusinessException(ResumeScreeningErrorCode.RESUME_PARSE_FAILED.code(), ex.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeParseResultVO getParseResult(Long attachmentId) {
        Long tenantId = supportService.requiredTenantId();
        ResumeParseResultEntity entity = parseResultRepository
            .findByTenantIdAndResumeAttachmentIdAndDeletedFalse(tenantId, attachmentId)
            .orElseThrow(() -> new BusinessException(ResumeScreeningErrorCode.RESUME_PARSE_RESULT_NOT_FOUND));
        return toParseResultVO(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ResumeListItemVO> pageResumes(ResumeListQueryRequest request) {
        Long tenantId = supportService.requiredTenantId();
        List<ResumeAttachmentEntity> attachments = request.getCandidateId() != null
            ? attachmentRepository.findByTenantIdAndCandidateIdAndDeletedFalseOrderByCreatedAtDesc(tenantId, request.getCandidateId())
            : attachmentRepository.findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(tenantId);

        Map<Long, CandidateEntity> candidateMap = candidateRepository
            .findByTenantIdAndIdInAndDeletedFalse(tenantId, attachments.stream().map(ResumeAttachmentEntity::getCandidateId).collect(Collectors.toSet()))
            .stream().collect(Collectors.toMap(CandidateEntity::getId, item -> item));

        Map<Long, ResumeParseResultEntity> parseResultMap = parseResultRepository
            .findByTenantIdAndResumeAttachmentIdInAndDeletedFalse(tenantId, attachments.stream().map(ResumeAttachmentEntity::getId).collect(Collectors.toSet()))
            .stream().collect(Collectors.toMap(ResumeParseResultEntity::getResumeAttachmentId, item -> item));

        String keyword = request.getKeyword() == null ? null : request.getKeyword().trim().toLowerCase(Locale.ROOT);
        List<ResumeListItemVO> filtered = attachments.stream().map(item -> {
            CandidateEntity candidate = candidateMap.get(item.getCandidateId());
            ResumeParseResultEntity parseResult = parseResultMap.get(item.getId());
            ResumeListItemVO vo = new ResumeListItemVO();
            vo.setCandidateId(item.getCandidateId());
            vo.setCandidateName(candidate == null ? "" : candidate.getCandidateName());
            vo.setPhone(candidate == null ? null : candidate.getPhone());
            vo.setEmail(candidate == null ? null : candidate.getEmail());
            vo.setSourceChannel(candidate == null ? null : candidate.getSourceChannel());
            vo.setResumeAttachmentId(item.getId());
            vo.setFileName(item.getFileName());
            vo.setFileType(item.getFileType());
            vo.setParseStatus(parseResult == null ? ResumeParseStatusEnum.PENDING.name() : parseResult.getParseStatus().name());
            vo.setParsedAt(parseResult == null ? null : parseResult.getParsedAt());
            vo.setUpdatedAt(item.getUpdatedAt());
            return vo;
        }).filter(item -> {
            if (keyword == null || keyword.isBlank()) {
                return true;
            }
            return (item.getCandidateName() != null && item.getCandidateName().toLowerCase(Locale.ROOT).contains(keyword))
                || (item.getFileName() != null && item.getFileName().toLowerCase(Locale.ROOT).contains(keyword));
        }).filter(item -> request.getParseStatus() == null || request.getParseStatus().isBlank()
            || request.getParseStatus().equalsIgnoreCase(item.getParseStatus())).toList();

        int pageNo = request.getPageNo();
        int pageSize = request.getPageSize();
        int from = Math.max(0, (pageNo - 1) * pageSize);
        int to = Math.min(filtered.size(), from + pageSize);
        List<ResumeListItemVO> records = from >= filtered.size() ? List.of() : filtered.subList(from, to);
        return new PageResponse<>((long) filtered.size(), pageNo, pageSize, records);
    }

    private ResumeParseResultVO toParseResultVO(ResumeParseResultEntity entity) {
        ResumeParseResultVO vo = new ResumeParseResultVO();
        vo.setId(entity.getId());
        vo.setCandidateId(entity.getCandidateId());
        vo.setResumeAttachmentId(entity.getResumeAttachmentId());
        vo.setParseStatus(entity.getParseStatus().name());
        vo.setParseRetryCount(entity.getParseRetryCount());
        vo.setRawText(entity.getRawText());
        vo.setStructuredJson(entity.getStructuredJson());
        vo.setParserName(entity.getParserName());
        vo.setParserVersion(entity.getParserVersion());
        vo.setErrorCode(entity.getErrorCode());
        vo.setErrorMessage(entity.getErrorMessage());
        vo.setParsedAt(entity.getParsedAt());
        return vo;
    }
}
