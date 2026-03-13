package com.recruitment.system.resumescreening.service;

import com.recruitment.system.common.api.PageResponse;
import com.recruitment.system.resumescreening.dto.ResumeScreeningResultMarkRequest;
import com.recruitment.system.resumescreening.dto.ResumeScreeningResultQueryRequest;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.entity.ResumeScreeningResultEntity;
import com.recruitment.system.resumescreening.vo.ResumeScreeningResultVO;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ResumeScreeningResultServiceImpl implements ResumeScreeningResultService {

    private static final String BIZ_TYPE = "RESUME_SCREENING";

    private final ResumeScreeningSupportService supportService;
    private final com.recruitment.system.resumescreening.repository.ResumeScreeningResultRepository resultRepository;
    private final com.recruitment.system.resumescreening.repository.CandidateRepository candidateRepository;
    private final AuditLogService auditLogService;
    private final OperationLogService operationLogService;

    public ResumeScreeningResultServiceImpl(ResumeScreeningSupportService supportService,
                                            com.recruitment.system.resumescreening.repository.ResumeScreeningResultRepository resultRepository,
                                            com.recruitment.system.resumescreening.repository.CandidateRepository candidateRepository,
                                            AuditLogService auditLogService,
                                            OperationLogService operationLogService) {
        this.supportService = supportService;
        this.resultRepository = resultRepository;
        this.candidateRepository = candidateRepository;
        this.auditLogService = auditLogService;
        this.operationLogService = operationLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ResumeScreeningResultVO> pageResults(Long taskId, ResumeScreeningResultQueryRequest request) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getTaskOrThrow(tenantId, taskId);

        List<ResumeScreeningResultEntity> allResults = resultRepository
            .findByTenantIdAndScreeningTaskIdAndDeletedFalse(tenantId, taskId);

        Set<Long> candidateIds = allResults.stream().map(ResumeScreeningResultEntity::getCandidateId).collect(Collectors.toSet());
        Map<Long, CandidateEntity> candidateMap = candidateRepository.findByTenantIdAndIdInAndDeletedFalse(tenantId, candidateIds)
            .stream().collect(Collectors.toMap(CandidateEntity::getId, item -> item));

        List<ResumeScreeningResultVO> filtered = allResults.stream()
            .filter(item -> request.getResultStatus() == null || request.getResultStatus().isBlank()
                || request.getResultStatus().equalsIgnoreCase(item.getResultStatus().name()))
            .filter(item -> request.getMatchLevel() == null || request.getMatchLevel().isBlank()
                || request.getMatchLevel().equalsIgnoreCase(item.getMatchLevel()))
            .filter(item -> request.getHrMarkStatus() == null || request.getHrMarkStatus().isBlank()
                || request.getHrMarkStatus().equalsIgnoreCase(item.getHrMarkStatus().name()))
            .map(item -> toResultVO(item, candidateMap.get(item.getCandidateId())))
            .toList();

        int pageNo = request.getPageNo();
        int pageSize = request.getPageSize();
        int from = Math.max(0, (pageNo - 1) * pageSize);
        int to = Math.min(filtered.size(), from + pageSize);
        List<ResumeScreeningResultVO> records = from >= filtered.size() ? List.of() : filtered.subList(from, to);
        return new PageResponse<>((long) filtered.size(), pageNo, pageSize, records);
    }

    @Override
    @Transactional
    public ResumeScreeningResultVO markResult(Long resultId, ResumeScreeningResultMarkRequest request) {
        Long tenantId = supportService.requiredTenantId();
        ResumeScreeningResultEntity result = supportService.getScreeningResultOrThrow(tenantId, resultId);

        String before = supportService.writeValue(Map.of(
            "hrMarkStatus", result.getHrMarkStatus().name(),
            "hrRemark", result.getHrRemark()
        ));

        result.setHrMarkStatus(request.getHrMarkStatus());
        result.setHrRemark(request.getHrRemark());
        resultRepository.save(result);

        auditLogService.record(BIZ_TYPE, String.valueOf(resultId), "MARK_RESULT",
            "HR mark screening result", before,
            supportService.writeValue(Map.of("hrMarkStatus", request.getHrMarkStatus().name(), "hrRemark", request.getHrRemark())));
        operationLogService.record("MARK_RESULT", BIZ_TYPE, String.valueOf(resultId), "SUCCESS", "HR mark screening result");

        CandidateEntity candidate = candidateRepository.findByIdAndTenantIdAndDeletedFalse(result.getCandidateId(), tenantId).orElse(null);
        return toResultVO(result, candidate);
    }

    @Override
    @Transactional(readOnly = true)
    public String exportCsv(Long taskId) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getTaskOrThrow(tenantId, taskId);
        List<ResumeScreeningResultEntity> results = resultRepository.findByTenantIdAndScreeningTaskIdAndDeletedFalse(tenantId, taskId);

        Map<Long, String> candidateNameMap = candidateRepository
            .findByTenantIdAndIdInAndDeletedFalse(tenantId, results.stream().map(ResumeScreeningResultEntity::getCandidateId).collect(Collectors.toSet()))
            .stream().collect(Collectors.toMap(CandidateEntity::getId, CandidateEntity::getCandidateName));

        StringBuilder sb = new StringBuilder();
        sb.append("resultId,candidateName,matchScore,matchLevel,suggestNextRound,hrMarkStatus,hrRemark,recommendationReason\n");
        for (ResumeScreeningResultEntity item : results) {
            sb.append(item.getId()).append(",")
                .append(csvEscape(candidateNameMap.getOrDefault(item.getCandidateId(), ""))).append(",")
                .append(item.getMatchScore() == null ? "" : item.getMatchScore()).append(",")
                .append(csvEscape(item.getMatchLevel())).append(",")
                .append(item.getSuggestNextRound() == null ? "" : item.getSuggestNextRound()).append(",")
                .append(item.getHrMarkStatus() == null ? "" : item.getHrMarkStatus().name()).append(",")
                .append(csvEscape(item.getHrRemark())).append(",")
                .append(csvEscape(item.getRecommendationReason()))
                .append("\n");
        }
        return sb.toString();
    }

    private ResumeScreeningResultVO toResultVO(ResumeScreeningResultEntity entity, CandidateEntity candidate) {
        ResumeScreeningResultVO vo = new ResumeScreeningResultVO();
        vo.setId(entity.getId());
        vo.setScreeningTaskId(entity.getScreeningTaskId());
        vo.setCandidateId(entity.getCandidateId());
        vo.setCandidateName(candidate == null ? "" : candidate.getCandidateName());
        vo.setResumeAttachmentId(entity.getResumeAttachmentId());
        vo.setResumeParseResultId(entity.getResumeParseResultId());
        vo.setResultStatus(entity.getResultStatus().name());
        vo.setMatchScore(entity.getMatchScore());
        vo.setMatchLevel(entity.getMatchLevel());
        vo.setMatchedItems(supportService.readList(entity.getMatchedItems()));
        vo.setUnmatchedItems(supportService.readList(entity.getUnmatchedItems()));
        vo.setRiskTips(supportService.readList(entity.getRiskTips()));
        vo.setRecommendationReason(entity.getRecommendationReason());
        vo.setSuggestNextRound(entity.getSuggestNextRound());
        vo.setHrMarkStatus(entity.getHrMarkStatus() == null ? null : entity.getHrMarkStatus().name());
        vo.setHrRemark(entity.getHrRemark());
        vo.setErrorCode(entity.getErrorCode());
        vo.setErrorMessage(entity.getErrorMessage());
        vo.setCompletedAt(entity.getCompletedAt());
        return vo;
    }

    private String csvEscape(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
