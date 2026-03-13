package com.recruitment.system.performance.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.recruitment.system.common.context.UserContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.performance.dto.PerformanceAnalyzeRequest;
import com.recruitment.system.performance.dto.PerformanceAssessmentCreateRequest;
import com.recruitment.system.performance.dto.PerformanceAttendanceLinkSaveRequest;
import com.recruitment.system.performance.dto.PerformanceKpiRecordSaveRequest;
import com.recruitment.system.performance.dto.PerformanceManualReviewRequest;
import com.recruitment.system.performance.dto.PerformanceSupervisorReviewSaveRequest;
import com.recruitment.system.performance.dto.PerformanceTemplateSaveRequest;
import com.recruitment.system.performance.entity.PerformanceAssessmentEntity;
import com.recruitment.system.performance.entity.PerformanceAttendanceLinkEntity;
import com.recruitment.system.performance.entity.PerformanceKpiRecordEntity;
import com.recruitment.system.performance.entity.PerformanceSupervisorReviewEntity;
import com.recruitment.system.performance.entity.PerformanceTemplateEntity;
import com.recruitment.system.performance.enums.PerformanceAssessmentStatusEnum;
import com.recruitment.system.performance.enums.PerformanceErrorCode;
import com.recruitment.system.performance.repository.PerformanceAssessmentRepository;
import com.recruitment.system.performance.repository.PerformanceAttendanceLinkRepository;
import com.recruitment.system.performance.repository.PerformanceKpiRecordRepository;
import com.recruitment.system.performance.repository.PerformanceSupervisorReviewRepository;
import com.recruitment.system.performance.repository.PerformanceTemplateRepository;
import com.recruitment.system.performance.vo.PerformanceAssessmentVO;
import com.recruitment.system.performance.vo.PerformanceAttendanceLinkVO;
import com.recruitment.system.performance.vo.PerformanceKpiRecordVO;
import com.recruitment.system.performance.vo.PerformanceMetricItemVO;
import com.recruitment.system.performance.vo.PerformanceSupervisorReviewVO;
import com.recruitment.system.performance.vo.PerformanceTemplateVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class PerformanceServiceImpl implements PerformanceService {

    private final PerformanceSupportService supportService;
    private final PerformanceRuleEngineService ruleEngineService;
    private final PerformanceAiSummaryService aiSummaryService;
    private final PerformanceTemplateRepository templateRepository;
    private final PerformanceAssessmentRepository assessmentRepository;
    private final PerformanceKpiRecordRepository kpiRecordRepository;
    private final PerformanceAttendanceLinkRepository attendanceLinkRepository;
    private final PerformanceSupervisorReviewRepository supervisorReviewRepository;

    public PerformanceServiceImpl(PerformanceSupportService supportService,
                                  PerformanceRuleEngineService ruleEngineService,
                                  PerformanceAiSummaryService aiSummaryService,
                                  PerformanceTemplateRepository templateRepository,
                                  PerformanceAssessmentRepository assessmentRepository,
                                  PerformanceKpiRecordRepository kpiRecordRepository,
                                  PerformanceAttendanceLinkRepository attendanceLinkRepository,
                                  PerformanceSupervisorReviewRepository supervisorReviewRepository) {
        this.supportService = supportService;
        this.ruleEngineService = ruleEngineService;
        this.aiSummaryService = aiSummaryService;
        this.templateRepository = templateRepository;
        this.assessmentRepository = assessmentRepository;
        this.kpiRecordRepository = kpiRecordRepository;
        this.attendanceLinkRepository = attendanceLinkRepository;
        this.supervisorReviewRepository = supervisorReviewRepository;
    }

    @Override
    @Transactional
    public PerformanceTemplateVO createTemplate(PerformanceTemplateSaveRequest request) {
        PerformanceTemplateEntity entity = new PerformanceTemplateEntity();
        applyTemplate(entity, request);
        return toTemplateVO(templateRepository.save(entity));
    }

    @Override
    @Transactional
    public PerformanceTemplateVO updateTemplate(Long templateId, PerformanceTemplateSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        PerformanceTemplateEntity entity = supportService.getTemplateOrThrow(tenantId, templateId);
        applyTemplate(entity, request);
        return toTemplateVO(templateRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerformanceTemplateVO> listTemplates() {
        Long tenantId = supportService.requiredTenantId();
        return templateRepository.findByTenantIdAndDeletedFalseOrderByUpdatedAtDesc(tenantId)
            .stream().map(this::toTemplateVO).toList();
    }

    @Override
    @Transactional
    public PerformanceAssessmentVO createAssessment(PerformanceAssessmentCreateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getTemplateOrThrow(tenantId, request.getTemplateId());

        PerformanceAssessmentEntity entity = new PerformanceAssessmentEntity();
        entity.setEmployeeId(request.getEmployeeId());
        entity.setEmployeeNo(request.getEmployeeNo());
        entity.setEmployeeName(request.getEmployeeName());
        entity.setDepartmentName(request.getDepartmentName());
        entity.setTeamName(request.getTeamName());
        entity.setAssessmentPeriod(request.getAssessmentPeriod());
        entity.setTemplateId(request.getTemplateId());
        entity.setPerformanceDataJson(supportService.writeValue(request.getPerformanceData()));
        entity.setStatus(PerformanceAssessmentStatusEnum.DRAFT);
        entity.setManualOverride(Boolean.FALSE);

        return getAssessmentVO(assessmentRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerformanceAssessmentVO> listAssessments() {
        Long tenantId = supportService.requiredTenantId();
        return assessmentRepository.findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(tenantId)
            .stream().map(this::getAssessmentVO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PerformanceAssessmentVO getAssessment(Long assessmentId) {
        Long tenantId = supportService.requiredTenantId();
        return getAssessmentVO(supportService.getAssessmentOrThrow(tenantId, assessmentId));
    }

    @Override
    @Transactional
    public PerformanceKpiRecordVO addKpiRecord(Long assessmentId, PerformanceKpiRecordSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getAssessmentOrThrow(tenantId, assessmentId);

        PerformanceKpiRecordEntity entity = new PerformanceKpiRecordEntity();
        entity.setAssessmentId(assessmentId);
        entity.setObjectiveType(request.getObjectiveType());
        entity.setObjectiveName(request.getObjectiveName());
        entity.setTargetValue(request.getTargetValue());
        entity.setActualValue(request.getActualValue());
        entity.setWeight(request.getWeight());
        entity.setComment(request.getComment());

        BigDecimal completionRate = BigDecimal.ZERO;
        if (request.getTargetValue() != null && request.getTargetValue().compareTo(BigDecimal.ZERO) > 0) {
            completionRate = request.getActualValue().divide(request.getTargetValue(), 4, RoundingMode.HALF_UP);
        }
        if (completionRate.compareTo(BigDecimal.ONE) > 0) {
            completionRate = BigDecimal.ONE;
        }
        entity.setCompletionRate(completionRate);

        return toKpiVO(kpiRecordRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerformanceKpiRecordVO> listKpiRecords(Long assessmentId) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getAssessmentOrThrow(tenantId, assessmentId);
        return kpiRecordRepository.findByTenantIdAndAssessmentIdAndDeletedFalseOrderByCreatedAtDesc(tenantId, assessmentId)
            .stream().map(this::toKpiVO).toList();
    }

    @Override
    @Transactional
    public PerformanceAttendanceLinkVO addAttendanceLink(Long assessmentId, PerformanceAttendanceLinkSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getAssessmentOrThrow(tenantId, assessmentId);
        if (request.getDateTo().isBefore(request.getDateFrom())) {
            throw new BusinessException(PerformanceErrorCode.INVALID_REQUEST.code(), "dateTo cannot be earlier than dateFrom");
        }

        PerformanceAttendanceLinkEntity entity = new PerformanceAttendanceLinkEntity();
        entity.setAssessmentId(assessmentId);
        entity.setDateFrom(request.getDateFrom());
        entity.setDateTo(request.getDateTo());
        entity.setLateCount(request.getLateCount());
        entity.setAbsentCount(request.getAbsentCount());
        entity.setLeaveDays(request.getLeaveDays());
        entity.setOvertimeHours(request.getOvertimeHours());
        entity.setAttendanceEvidenceJson(supportService.writeValue(request.getAttendanceEvidence() == null ? Map.of() : request.getAttendanceEvidence()));

        BigDecimal attendanceScore = new BigDecimal("100")
            .subtract(BigDecimal.valueOf(request.getLateCount()).multiply(new BigDecimal("2")))
            .subtract(BigDecimal.valueOf(request.getAbsentCount()).multiply(new BigDecimal("10")))
            .subtract(request.getLeaveDays())
            .subtract(request.getOvertimeHours().multiply(new BigDecimal("0.2")));
        if (attendanceScore.compareTo(BigDecimal.ZERO) < 0) {
            attendanceScore = BigDecimal.ZERO;
        }
        entity.setAttendanceScore(attendanceScore.setScale(2, RoundingMode.HALF_UP));

        return toAttendanceVO(attendanceLinkRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerformanceAttendanceLinkVO> listAttendanceLinks(Long assessmentId) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getAssessmentOrThrow(tenantId, assessmentId);
        return attendanceLinkRepository.findByTenantIdAndAssessmentIdAndDeletedFalseOrderByCreatedAtDesc(tenantId, assessmentId)
            .stream().map(this::toAttendanceVO).toList();
    }

    @Override
    @Transactional
    public PerformanceSupervisorReviewVO addSupervisorReview(Long assessmentId, PerformanceSupervisorReviewSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getAssessmentOrThrow(tenantId, assessmentId);

        PerformanceSupervisorReviewEntity entity = new PerformanceSupervisorReviewEntity();
        entity.setAssessmentId(assessmentId);
        entity.setReviewerUserId(request.getReviewerUserId());
        entity.setReviewerName(request.getReviewerName());
        entity.setLeadershipScore(request.getLeadershipScore());
        entity.setCollaborationScore(request.getCollaborationScore());
        entity.setExecutionScore(request.getExecutionScore());
        entity.setInnovationScore(request.getInnovationScore());
        entity.setStrengthComment(request.getStrengthComment());
        entity.setImprovementComment(request.getImprovementComment());
        entity.setRiskComment(request.getRiskComment());

        BigDecimal overall = request.getLeadershipScore()
            .add(request.getCollaborationScore())
            .add(request.getExecutionScore())
            .add(request.getInnovationScore())
            .divide(new BigDecimal("4"), 2, RoundingMode.HALF_UP);
        entity.setOverallScore(overall);

        return toSupervisorVO(supervisorReviewRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerformanceSupervisorReviewVO> listSupervisorReviews(Long assessmentId) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getAssessmentOrThrow(tenantId, assessmentId);
        return supervisorReviewRepository.findByTenantIdAndAssessmentIdAndDeletedFalseOrderByCreatedAtDesc(tenantId, assessmentId)
            .stream().map(this::toSupervisorVO).toList();
    }

    @Override
    @Transactional
    public PerformanceAssessmentVO analyze(Long assessmentId, PerformanceAnalyzeRequest request) {
        Long tenantId = supportService.requiredTenantId();
        PerformanceAssessmentEntity assessment = supportService.getAssessmentOrThrow(tenantId, assessmentId);
        PerformanceTemplateEntity template = supportService.getTemplateOrThrow(tenantId, assessment.getTemplateId());

        List<PerformanceMetricItemVO> metrics = metricItems(assessment);
        List<PerformanceKpiRecordEntity> kpis = kpiRecordRepository.findByTenantIdAndAssessmentIdAndDeletedFalseOrderByCreatedAtDesc(tenantId, assessmentId);
        List<PerformanceAttendanceLinkEntity> attendanceLinks = attendanceLinkRepository.findByTenantIdAndAssessmentIdAndDeletedFalseOrderByCreatedAtDesc(tenantId, assessmentId);
        List<PerformanceSupervisorReviewEntity> supervisorReviews = supervisorReviewRepository.findByTenantIdAndAssessmentIdAndDeletedFalseOrderByCreatedAtDesc(tenantId, assessmentId);

        PerformanceRuleEngineService.PerformanceRuleResult ruleResult = ruleEngineService.evaluate(
            PerformanceRuleEngineService.PerformanceRuleInput.builder()
                .metrics(metrics.stream().map(item -> PerformanceRuleEngineService.MetricData.builder()
                    .completionRate(item.getCompletionRate())
                    .weight(item.getWeight())
                    .build()).toList())
                .kpis(kpis.stream().map(item -> PerformanceRuleEngineService.KpiData.builder()
                    .completionRate(item.getCompletionRate())
                    .weight(item.getWeight())
                    .build()).toList())
                .attendanceLinks(attendanceLinks.stream().map(item -> PerformanceRuleEngineService.AttendanceData.builder()
                    .lateCount(item.getLateCount())
                    .absentCount(item.getAbsentCount())
                    .leaveDays(item.getLeaveDays())
                    .overtimeHours(item.getOvertimeHours())
                    .build()).toList())
                .supervisorReviews(supervisorReviews.stream().map(item -> PerformanceRuleEngineService.SupervisorData.builder()
                    .overallScore(item.getOverallScore())
                    .build()).toList())
                .scoringConfig(supportService.readMap(template.getScoringConfigJson()))
                .build()
        );

        Map<String, Object> ruleMap = Map.of(
            "metricScore", ruleResult.getMetricScore(),
            "kpiScore", ruleResult.getKpiScore(),
            "attendanceScore", ruleResult.getAttendanceScore(),
            "supervisorScore", ruleResult.getSupervisorScore(),
            "finalScore", ruleResult.getFinalScore(),
            "gradeSuggestion", ruleResult.getGradeSuggestion().name(),
            "strengths", ruleResult.getStrengths(),
            "improvements", ruleResult.getImprovements(),
            "riskTips", ruleResult.getRiskTips(),
            "evidence", ruleResult.getEvidence()
        );

        PerformanceAiSummaryService.AiSummaryBundle aiSummary = aiSummaryService.summarize(
            assessmentId,
            assessment,
            metrics,
            kpis,
            attendanceLinks,
            supervisorReviews,
            ruleMap,
            request
        );

        assessment.setMetricScore(ruleResult.getMetricScore());
        assessment.setKpiScore(ruleResult.getKpiScore());
        assessment.setAttendanceScore(ruleResult.getAttendanceScore());
        assessment.setSupervisorScore(ruleResult.getSupervisorScore());
        assessment.setRuleScore(ruleResult.getFinalScore());
        assessment.setFinalScore(ruleResult.getFinalScore());
        assessment.setGradeSuggestion(ruleResult.getGradeSuggestion());
        assessment.setRuleEvidenceJson(supportService.writeValue(ruleResult.getEvidence()));

        assessment.setOverallComment(aiSummary.overallComment());
        assessment.setIndicatorSummary(aiSummary.indicatorSummary());
        assessment.setStrengthsJson(supportService.writeValue(aiSummary.strengths()));
        assessment.setImprovementsJson(supportService.writeValue(aiSummary.improvements()));
        assessment.setPromotionSuggestion(aiSummary.promotionSuggestion());
        assessment.setRiskTipsJson(supportService.writeValue(aiSummary.riskTips()));

        assessment.setStatus(PerformanceAssessmentStatusEnum.ANALYZED);
        assessment.setManualOverride(Boolean.FALSE);
        return getAssessmentVO(assessmentRepository.save(assessment));
    }

    @Override
    @Transactional
    public PerformanceAssessmentVO manualReview(Long assessmentId, PerformanceManualReviewRequest request) {
        Long tenantId = supportService.requiredTenantId();
        PerformanceAssessmentEntity assessment = supportService.getAssessmentOrThrow(tenantId, assessmentId);

        assessment.setManualOverride(Boolean.TRUE);
        assessment.setManualGrade(request.getManualGrade());
        assessment.setManualComment(request.getManualComment());
        assessment.setManualStrengthsJson(supportService.writeValue(request.getStrengths() == null ? List.of() : request.getStrengths()));
        assessment.setManualImprovementsJson(supportService.writeValue(request.getImprovements() == null ? List.of() : request.getImprovements()));
        assessment.setManualRiskTipsJson(supportService.writeValue(request.getRiskTips() == null ? List.of() : request.getRiskTips()));
        assessment.setReviewedBy(UserContextHolder.getUserId() == null ? "system" : UserContextHolder.getUserId());
        assessment.setReviewedAt(LocalDateTime.now());
        assessment.setStatus(PerformanceAssessmentStatusEnum.REVIEWED);

        return getAssessmentVO(assessmentRepository.save(assessment));
    }

    private void applyTemplate(PerformanceTemplateEntity entity, PerformanceTemplateSaveRequest request) {
        entity.setTemplateName(request.getTemplateName());
        entity.setTemplateVersion(request.getTemplateVersion());
        entity.setDescription(request.getDescription());

        Map<String, Object> config = request.getScoringConfig() == null ? Map.of(
            "metricWeight", 0.35,
            "kpiWeight", 0.30,
            "attendanceWeight", 0.15,
            "supervisorWeight", 0.20
        ) : request.getScoringConfig();
        entity.setScoringConfigJson(supportService.writeValue(config));
        entity.setActive(request.getActive() == null ? Boolean.TRUE : request.getActive());
    }

    private PerformanceAssessmentVO getAssessmentVO(PerformanceAssessmentEntity entity) {
        Long tenantId = supportService.requiredTenantId();
        List<PerformanceKpiRecordEntity> kpis = kpiRecordRepository.findByTenantIdAndAssessmentIdAndDeletedFalseOrderByCreatedAtDesc(tenantId, entity.getId());
        List<PerformanceAttendanceLinkEntity> attendanceLinks = attendanceLinkRepository.findByTenantIdAndAssessmentIdAndDeletedFalseOrderByCreatedAtDesc(tenantId, entity.getId());
        List<PerformanceSupervisorReviewEntity> supervisorReviews = supervisorReviewRepository.findByTenantIdAndAssessmentIdAndDeletedFalseOrderByCreatedAtDesc(tenantId, entity.getId());

        PerformanceAssessmentVO vo = new PerformanceAssessmentVO();
        vo.setId(entity.getId());
        vo.setEmployeeId(entity.getEmployeeId());
        vo.setEmployeeNo(entity.getEmployeeNo());
        vo.setEmployeeName(entity.getEmployeeName());
        vo.setDepartmentName(entity.getDepartmentName());
        vo.setTeamName(entity.getTeamName());
        vo.setAssessmentPeriod(entity.getAssessmentPeriod());
        vo.setTemplateId(entity.getTemplateId());
        vo.setStatus(entity.getStatus().name());

        vo.setPerformanceData(metricItems(entity));
        vo.setMetricScore(entity.getMetricScore());
        vo.setKpiScore(entity.getKpiScore());
        vo.setAttendanceScore(entity.getAttendanceScore());
        vo.setSupervisorScore(entity.getSupervisorScore());
        vo.setFinalScore(entity.getFinalScore());
        vo.setGradeSuggestion(entity.getGradeSuggestion() == null ? null : entity.getGradeSuggestion().name());
        vo.setRuleEvidence(supportService.readMap(entity.getRuleEvidenceJson()));

        vo.setOverallComment(entity.getOverallComment());
        vo.setIndicatorSummary(entity.getIndicatorSummary());
        vo.setStrengths(supportService.readStringList(entity.getStrengthsJson()));
        vo.setImprovements(supportService.readStringList(entity.getImprovementsJson()));
        vo.setPromotionSuggestion(entity.getPromotionSuggestion());
        vo.setRiskTips(supportService.readStringList(entity.getRiskTipsJson()));

        vo.setManualOverride(entity.getManualOverride());
        vo.setManualGrade(entity.getManualGrade() == null ? null : entity.getManualGrade().name());
        vo.setManualComment(entity.getManualComment());
        vo.setManualStrengths(supportService.readStringList(entity.getManualStrengthsJson()));
        vo.setManualImprovements(supportService.readStringList(entity.getManualImprovementsJson()));
        vo.setManualRiskTips(supportService.readStringList(entity.getManualRiskTipsJson()));

        vo.setReviewedBy(entity.getReviewedBy());
        vo.setReviewedAt(entity.getReviewedAt());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());

        return vo;
    }

    private List<PerformanceMetricItemVO> metricItems(PerformanceAssessmentEntity entity) {
        return supportService.readList(entity.getPerformanceDataJson(), new TypeReference<>() {
        });
    }

    private PerformanceTemplateVO toTemplateVO(PerformanceTemplateEntity entity) {
        PerformanceTemplateVO vo = new PerformanceTemplateVO();
        vo.setId(entity.getId());
        vo.setTemplateName(entity.getTemplateName());
        vo.setTemplateVersion(entity.getTemplateVersion());
        vo.setDescription(entity.getDescription());
        vo.setScoringConfig(supportService.readMap(entity.getScoringConfigJson()));
        vo.setActive(entity.getActive());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private PerformanceKpiRecordVO toKpiVO(PerformanceKpiRecordEntity entity) {
        PerformanceKpiRecordVO vo = new PerformanceKpiRecordVO();
        vo.setId(entity.getId());
        vo.setAssessmentId(entity.getAssessmentId());
        vo.setObjectiveType(entity.getObjectiveType().name());
        vo.setObjectiveName(entity.getObjectiveName());
        vo.setTargetValue(entity.getTargetValue());
        vo.setActualValue(entity.getActualValue());
        vo.setCompletionRate(entity.getCompletionRate());
        vo.setWeight(entity.getWeight());
        vo.setComment(entity.getComment());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    private PerformanceAttendanceLinkVO toAttendanceVO(PerformanceAttendanceLinkEntity entity) {
        PerformanceAttendanceLinkVO vo = new PerformanceAttendanceLinkVO();
        vo.setId(entity.getId());
        vo.setAssessmentId(entity.getAssessmentId());
        vo.setDateFrom(entity.getDateFrom());
        vo.setDateTo(entity.getDateTo());
        vo.setLateCount(entity.getLateCount());
        vo.setAbsentCount(entity.getAbsentCount());
        vo.setLeaveDays(entity.getLeaveDays());
        vo.setOvertimeHours(entity.getOvertimeHours());
        vo.setAttendanceScore(entity.getAttendanceScore());
        vo.setAttendanceEvidence(supportService.readMap(entity.getAttendanceEvidenceJson()));
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    private PerformanceSupervisorReviewVO toSupervisorVO(PerformanceSupervisorReviewEntity entity) {
        PerformanceSupervisorReviewVO vo = new PerformanceSupervisorReviewVO();
        vo.setId(entity.getId());
        vo.setAssessmentId(entity.getAssessmentId());
        vo.setReviewerUserId(entity.getReviewerUserId());
        vo.setReviewerName(entity.getReviewerName());
        vo.setLeadershipScore(entity.getLeadershipScore());
        vo.setCollaborationScore(entity.getCollaborationScore());
        vo.setExecutionScore(entity.getExecutionScore());
        vo.setInnovationScore(entity.getInnovationScore());
        vo.setOverallScore(entity.getOverallScore());
        vo.setStrengthComment(entity.getStrengthComment());
        vo.setImprovementComment(entity.getImprovementComment());
        vo.setRiskComment(entity.getRiskComment());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }
}
