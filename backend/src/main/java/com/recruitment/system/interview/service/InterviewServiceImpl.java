package com.recruitment.system.interview.service;

import com.recruitment.system.common.context.UserContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.interview.adapter.AiInterviewEvaluationAdapter;
import com.recruitment.system.interview.adapter.AiInterviewEvaluationCommand;
import com.recruitment.system.interview.adapter.AiInterviewEvaluationItem;
import com.recruitment.system.interview.adapter.AiInterviewEvaluationResult;
import com.recruitment.system.interview.adapter.AiInterviewQuestionAdapter;
import com.recruitment.system.interview.adapter.AiInterviewQuestionCommand;
import com.recruitment.system.interview.adapter.AiInterviewQuestionItem;
import com.recruitment.system.interview.adapter.AiInterviewQuestionResult;
import com.recruitment.system.interview.dto.InterviewAnswerBatchSaveRequest;
import com.recruitment.system.interview.dto.InterviewAnswerItemRequest;
import com.recruitment.system.interview.dto.InterviewEvaluateRequest;
import com.recruitment.system.interview.dto.InterviewEvaluationAdjustRequest;
import com.recruitment.system.interview.dto.InterviewPlanCreateRequest;
import com.recruitment.system.interview.dto.InterviewPlanStatusUpdateRequest;
import com.recruitment.system.interview.dto.InterviewQuestionCreateRequest;
import com.recruitment.system.interview.dto.InterviewQuestionGenerateRequest;
import com.recruitment.system.interview.dto.InterviewQuestionUpdateRequest;
import com.recruitment.system.interview.dto.InterviewRecordUpdateRequest;
import com.recruitment.system.interview.entity.InterviewAnswerEntity;
import com.recruitment.system.interview.entity.InterviewEvaluationEntity;
import com.recruitment.system.interview.entity.InterviewPlanEntity;
import com.recruitment.system.interview.entity.InterviewQuestionEntity;
import com.recruitment.system.interview.entity.InterviewRecordEntity;
import com.recruitment.system.interview.enums.InterviewErrorCode;
import com.recruitment.system.interview.enums.InterviewEvaluationScopeEnum;
import com.recruitment.system.interview.enums.InterviewPlanStatusEnum;
import com.recruitment.system.interview.enums.InterviewQuestionCategoryEnum;
import com.recruitment.system.interview.enums.InterviewQuestionSourceEnum;
import com.recruitment.system.interview.enums.InterviewRecordStatusEnum;
import com.recruitment.system.interview.repository.InterviewAnswerRepository;
import com.recruitment.system.interview.repository.InterviewEvaluationRepository;
import com.recruitment.system.interview.repository.InterviewPlanRepository;
import com.recruitment.system.interview.repository.InterviewQuestionRepository;
import com.recruitment.system.interview.repository.InterviewRecordRepository;
import com.recruitment.system.interview.vo.InterviewAnswerVO;
import com.recruitment.system.interview.vo.InterviewEvaluationVO;
import com.recruitment.system.interview.vo.InterviewOverallEvaluationVO;
import com.recruitment.system.interview.vo.InterviewPlanDetailVO;
import com.recruitment.system.interview.vo.InterviewPlanVO;
import com.recruitment.system.interview.vo.InterviewQuestionEvaluationVO;
import com.recruitment.system.interview.vo.InterviewQuestionVO;
import com.recruitment.system.interview.vo.InterviewRecordVO;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.job.entity.JobRequirementEntity;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.entity.ResumeParseResultEntity;
import com.recruitment.system.resumescreening.enums.CandidateStatusEnum;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class InterviewServiceImpl implements InterviewService {

    private static final String BIZ_TYPE = "AI_INTERVIEW";

    private final InterviewSupportService supportService;
    private final InterviewPlanStateMachine stateMachine;
    private final InterviewPromptService promptService;
    private final AiInterviewQuestionAdapter questionAdapter;
    private final AiInterviewEvaluationAdapter evaluationAdapter;
    private final InterviewPlanRepository planRepository;
    private final InterviewQuestionRepository questionRepository;
    private final InterviewRecordRepository recordRepository;
    private final InterviewAnswerRepository answerRepository;
    private final InterviewEvaluationRepository evaluationRepository;
    private final CandidateRepository candidateRepository;
    private final AuditLogService auditLogService;
    private final OperationLogService operationLogService;

    public InterviewServiceImpl(InterviewSupportService supportService,
                                InterviewPlanStateMachine stateMachine,
                                InterviewPromptService promptService,
                                AiInterviewQuestionAdapter questionAdapter,
                                AiInterviewEvaluationAdapter evaluationAdapter,
                                InterviewPlanRepository planRepository,
                                InterviewQuestionRepository questionRepository,
                                InterviewRecordRepository recordRepository,
                                InterviewAnswerRepository answerRepository,
                                InterviewEvaluationRepository evaluationRepository,
                                CandidateRepository candidateRepository,
                                AuditLogService auditLogService,
                                OperationLogService operationLogService) {
        this.supportService = supportService;
        this.stateMachine = stateMachine;
        this.promptService = promptService;
        this.questionAdapter = questionAdapter;
        this.evaluationAdapter = evaluationAdapter;
        this.planRepository = planRepository;
        this.questionRepository = questionRepository;
        this.recordRepository = recordRepository;
        this.answerRepository = answerRepository;
        this.evaluationRepository = evaluationRepository;
        this.candidateRepository = candidateRepository;
        this.auditLogService = auditLogService;
        this.operationLogService = operationLogService;
    }

    @Override
    @Transactional
    public InterviewPlanVO createPlan(InterviewPlanCreateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getJobOrThrow(tenantId, request.getJobId());
        CandidateEntity candidate = supportService.getCandidateOrThrow(tenantId, request.getCandidateId());
        TalentProfileVersionEntity profileVersion = supportService.resolveTalentProfileVersionOrThrow(tenantId, request.getJobId(), request.getTalentProfileVersionId());
        ResumeParseResultEntity parseResult = supportService.getLatestSuccessResumeParseResultOrThrow(tenantId, request.getCandidateId());

        if (request.getScheduledStartAt() != null && request.getScheduledEndAt() != null
            && request.getScheduledEndAt().isBefore(request.getScheduledStartAt())) {
            throw new BusinessException(InterviewErrorCode.INVALID_REQUEST.code(), "scheduledEndAt cannot be earlier than scheduledStartAt");
        }

        InterviewPlanEntity plan = new InterviewPlanEntity();
        plan.setPlanName(resolvePlanName(request.getPlanName(), candidate.getCandidateName()));
        plan.setJobId(request.getJobId());
        plan.setCandidateId(request.getCandidateId());
        plan.setTalentProfileVersionId(profileVersion.getId());
        plan.setResumeParseResultId(parseResult.getId());
        plan.setPlanStatus(InterviewPlanStatusEnum.PENDING_INTERVIEW);
        plan.setScheduledStartAt(request.getScheduledStartAt());
        plan.setScheduledEndAt(request.getScheduledEndAt());
        plan.setManualAdjusted(Boolean.FALSE);
        plan.setRemark(request.getRemark());
        InterviewPlanEntity savedPlan = planRepository.save(plan);

        InterviewRecordEntity record = new InterviewRecordEntity();
        record.setPlanId(savedPlan.getId());
        record.setRecordStatus(InterviewRecordStatusEnum.DRAFT);
        record.setInterviewer(request.getInterviewer());
        record.setInterviewMode(request.getInterviewMode());
        recordRepository.save(record);

        if (candidate.getCandidateStatus() != CandidateStatusEnum.INTERVIEW) {
            candidate.setCandidateStatus(CandidateStatusEnum.INTERVIEW);
            candidateRepository.save(candidate);
        }

        auditLogService.record(BIZ_TYPE, String.valueOf(savedPlan.getId()), "CREATE_PLAN",
            "Create interview plan", null, supportService.writeValue(savedPlan));
        operationLogService.record("CREATE_PLAN", BIZ_TYPE, String.valueOf(savedPlan.getId()), "SUCCESS", "Create interview plan");

        return toPlanVO(savedPlan, candidate.getCandidateName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewPlanVO> listPlans() {
        Long tenantId = supportService.requiredTenantId();
        List<InterviewPlanEntity> plans = planRepository.findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(tenantId);
        Map<Long, String> candidateNameMap = loadCandidateNameMap(tenantId,
            plans.stream().map(InterviewPlanEntity::getCandidateId).collect(Collectors.toSet()));
        return plans.stream().map(item -> toPlanVO(item, candidateNameMap.get(item.getCandidateId()))).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InterviewPlanDetailVO getPlanDetail(Long planId) {
        Long tenantId = supportService.requiredTenantId();
        InterviewPlanEntity plan = supportService.getPlanOrThrow(tenantId, planId);
        CandidateEntity candidate = supportService.getCandidateOrThrow(tenantId, plan.getCandidateId());

        InterviewRecordEntity record = recordRepository.findByTenantIdAndPlanIdAndDeletedFalse(tenantId, planId).orElse(null);
        List<InterviewQuestionEntity> questions = questionRepository.findByTenantIdAndPlanIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(tenantId, planId, Boolean.TRUE);
        List<InterviewAnswerEntity> answers = answerRepository.findByTenantIdAndPlanIdAndDeletedFalseOrderByAnsweredAtAsc(tenantId, planId);

        InterviewPlanDetailVO detail = new InterviewPlanDetailVO();
        detail.setPlan(toPlanVO(plan, candidate.getCandidateName()));
        detail.setRecord(record == null ? null : toRecordVO(record));
        detail.setQuestions(questions.stream().map(this::toQuestionVO).toList());
        detail.setAnswers(toAnswerVOList(answers, questions));
        detail.setEvaluation(getEvaluationInternal(tenantId, planId));
        return detail;
    }

    @Override
    @Transactional
    public InterviewPlanVO updatePlanStatus(Long planId, InterviewPlanStatusUpdateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        InterviewPlanEntity plan = supportService.getPlanOrThrow(tenantId, planId);
        stateMachine.validateTransition(plan.getPlanStatus(), request.getTargetStatus());

        if (request.getTargetStatus() == InterviewPlanStatusEnum.INTERVIEWING && plan.getStartedAt() == null) {
            plan.setStartedAt(LocalDateTime.now());
        }
        if (request.getTargetStatus() == InterviewPlanStatusEnum.COMPLETED && plan.getEndedAt() == null) {
            plan.setEndedAt(LocalDateTime.now());
        }
        if (request.getTargetStatus() == InterviewPlanStatusEnum.PENDING_EVALUATION
            && answerRepository.findByTenantIdAndPlanIdAndDeletedFalse(tenantId, planId).isEmpty()) {
            throw new BusinessException(InterviewErrorCode.INVALID_REQUEST.code(), "Cannot enter pending evaluation without answers");
        }
        if (request.getTargetStatus() == InterviewPlanStatusEnum.EVALUATED
            && evaluationRepository.findByTenantIdAndPlanIdAndEvaluationScopeAndDeletedFalse(tenantId, planId, InterviewEvaluationScopeEnum.OVERALL).isEmpty()) {
            throw new BusinessException(InterviewErrorCode.INVALID_REQUEST.code(), "Cannot enter evaluated without overall evaluation");
        }

        InterviewRecordEntity record = recordRepository.findByTenantIdAndPlanIdAndDeletedFalse(tenantId, planId).orElse(null);
        if (record != null) {
            if (request.getTargetStatus() == InterviewPlanStatusEnum.INTERVIEWING && record.getStartedAt() == null) {
                record.setStartedAt(LocalDateTime.now());
            }
            if (request.getTargetStatus() == InterviewPlanStatusEnum.COMPLETED) {
                record.setRecordStatus(InterviewRecordStatusEnum.COMPLETED);
                if (record.getEndedAt() == null) {
                    record.setEndedAt(LocalDateTime.now());
                }
            }
            recordRepository.save(record);
        }

        plan.setPlanStatus(request.getTargetStatus());
        planRepository.save(plan);

        auditLogService.record(BIZ_TYPE, String.valueOf(planId), "UPDATE_STATUS",
            "Update interview plan status", null,
            supportService.writeValue(Map.of("targetStatus", request.getTargetStatus().name())));
        operationLogService.record("UPDATE_STATUS", BIZ_TYPE, String.valueOf(planId), "SUCCESS", "Update interview plan status");

        CandidateEntity candidate = supportService.getCandidateOrThrow(tenantId, plan.getCandidateId());
        return toPlanVO(plan, candidate.getCandidateName());
    }

    @Override
    @Transactional
    public List<InterviewQuestionVO> generateQuestions(Long planId, InterviewQuestionGenerateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        InterviewPlanEntity plan = supportService.getPlanOrThrow(tenantId, planId);

        JobEntity job = supportService.getJobOrThrow(tenantId, plan.getJobId());
        JobRequirementEntity requirement = supportService.getJobRequirementOrNull(tenantId, plan.getJobId());
        CandidateEntity candidate = supportService.getCandidateOrThrow(tenantId, plan.getCandidateId());
        ResumeParseResultEntity parseResult = supportService.getLatestSuccessResumeParseResultOrThrow(tenantId, plan.getCandidateId());
        TalentProfileVersionEntity profileVersion = supportService.resolveTalentProfileVersionOrThrow(tenantId, plan.getJobId(), plan.getTalentProfileVersionId());

        Map<String, Integer> questionConfig = resolveQuestionConfig(request);
        String questionConfigJson = supportService.writeValue(questionConfig);

        String model = isBlank(request.getModel()) ? promptService.questionDefaultModel() : request.getModel();
        Double temperature = request.getTemperature() == null ? promptService.questionDefaultTemperature() : request.getTemperature();
        Integer maxTokens = request.getMaxTokens() == null ? promptService.questionDefaultMaxTokens() : request.getMaxTokens();

        String systemPrompt = promptService.renderQuestionSystemPrompt();
        String userPrompt = promptService.renderQuestionUserPrompt(buildQuestionPromptVars(job,
            requirement,
            candidate,
            profileVersion,
            parseResult,
            questionConfigJson,
            request.getCustomInstruction()));

        AiInterviewQuestionResult aiResult = questionAdapter.generate(AiInterviewQuestionCommand.builder()
            .model(model)
            .temperature(temperature)
            .maxTokens(maxTokens)
            .jobJson(buildJobJson(job, requirement))
            .talentProfileJson(profileVersion.getProfileContentJson())
            .candidateJson(buildCandidateJson(candidate))
            .resumeJson(buildResumeJson(parseResult))
            .questionConfigJson(questionConfigJson)
            .systemPrompt(systemPrompt)
            .userPrompt(userPrompt)
            .build());

        List<InterviewQuestionEntity> oldAiQuestions = questionRepository
            .findByTenantIdAndPlanIdAndSourceTypeAndDeletedFalse(tenantId, planId, InterviewQuestionSourceEnum.AI);
        oldAiQuestions.forEach(item -> item.setActive(Boolean.FALSE));
        if (!oldAiQuestions.isEmpty()) {
            questionRepository.saveAll(oldAiQuestions);
        }

        List<InterviewQuestionEntity> activeQuestions = questionRepository
            .findByTenantIdAndPlanIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(tenantId, planId, Boolean.TRUE);
        int maxNo = activeQuestions.stream().map(InterviewQuestionEntity::getQuestionNo).max(Integer::compareTo).orElse(0);

        if (aiResult.getQuestions() == null || aiResult.getQuestions().isEmpty()) {
            throw new BusinessException(InterviewErrorCode.AI_QUESTION_GENERATION_FAILED.code(), "No question generated");
        }

        List<InterviewQuestionEntity> newQuestions = new ArrayList<>();
        for (AiInterviewQuestionItem item : aiResult.getQuestions()) {
            InterviewQuestionEntity entity = new InterviewQuestionEntity();
            entity.setPlanId(planId);
            entity.setQuestionNo(++maxNo);
            entity.setQuestionCategory(parseCategory(item.getQuestionCategory()));
            entity.setQuestionText(item.getQuestionText());
            entity.setExpectedPoints(supportService.writeValue(item.getExpectedPoints() == null ? List.of() : item.getExpectedPoints()));
            entity.setSourceType(InterviewQuestionSourceEnum.AI);
            entity.setActive(Boolean.TRUE);
            newQuestions.add(entity);
        }
        questionRepository.saveAll(newQuestions);

        auditLogService.record(BIZ_TYPE, String.valueOf(planId), "GENERATE_QUESTION",
            "Generate interview questions", null,
            supportService.writeValue(Map.of("generatedCount", newQuestions.size(), "retryCount", aiResult.getRetryCount())));
        operationLogService.record("GENERATE_QUESTION", BIZ_TYPE, String.valueOf(planId), "SUCCESS", "Generate interview questions");

        return listQuestions(planId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewQuestionVO> listQuestions(Long planId) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getPlanOrThrow(tenantId, planId);
        return questionRepository.findByTenantIdAndPlanIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(tenantId, planId, Boolean.TRUE)
            .stream().map(this::toQuestionVO).toList();
    }

    @Override
    @Transactional
    public InterviewQuestionVO addManualQuestion(Long planId, InterviewQuestionCreateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getPlanOrThrow(tenantId, planId);

        int maxNo = questionRepository.findByTenantIdAndPlanIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(tenantId, planId, Boolean.TRUE)
            .stream().map(InterviewQuestionEntity::getQuestionNo).max(Integer::compareTo).orElse(0);

        InterviewQuestionEntity entity = new InterviewQuestionEntity();
        entity.setPlanId(planId);
        entity.setQuestionNo(maxNo + 1);
        entity.setQuestionCategory(request.getQuestionCategory());
        entity.setQuestionText(request.getQuestionText());
        entity.setExpectedPoints(supportService.writeValue(request.getExpectedPoints() == null ? List.of() : request.getExpectedPoints()));
        entity.setSourceType(InterviewQuestionSourceEnum.MANUAL);
        entity.setActive(Boolean.TRUE);

        InterviewQuestionEntity saved = questionRepository.save(entity);
        operationLogService.record("ADD_QUESTION", BIZ_TYPE, String.valueOf(planId), "SUCCESS", "Add manual interview question");
        return toQuestionVO(saved);
    }

    @Override
    @Transactional
    public InterviewQuestionVO updateQuestion(Long questionId, InterviewQuestionUpdateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        InterviewQuestionEntity question = supportService.getQuestionOrThrow(tenantId, questionId);

        question.setQuestionCategory(request.getQuestionCategory());
        question.setQuestionText(request.getQuestionText());
        question.setExpectedPoints(supportService.writeValue(request.getExpectedPoints() == null ? List.of() : request.getExpectedPoints()));
        questionRepository.save(question);

        operationLogService.record("UPDATE_QUESTION", BIZ_TYPE, String.valueOf(question.getPlanId()), "SUCCESS", "Update interview question");
        return toQuestionVO(question);
    }

    @Override
    @Transactional
    public void deleteQuestion(Long questionId) {
        Long tenantId = supportService.requiredTenantId();
        InterviewQuestionEntity question = supportService.getQuestionOrThrow(tenantId, questionId);
        question.setActive(Boolean.FALSE);
        questionRepository.save(question);
        operationLogService.record("DELETE_QUESTION", BIZ_TYPE, String.valueOf(question.getPlanId()), "SUCCESS", "Delete interview question");
    }

    @Override
    @Transactional
    public InterviewRecordVO updateRecord(Long planId, InterviewRecordUpdateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getPlanOrThrow(tenantId, planId);

        InterviewRecordEntity record = supportService.getRecordOrCreate(tenantId, planId, null, null);
        if (request.getRecordStatus() != null) {
            record.setRecordStatus(request.getRecordStatus());
        }
        if (request.getInterviewer() != null) {
            record.setInterviewer(request.getInterviewer());
        }
        if (request.getInterviewMode() != null) {
            record.setInterviewMode(request.getInterviewMode());
        }
        if (request.getRecordSummary() != null) {
            record.setRecordSummary(request.getRecordSummary());
        }
        if (request.getStartedAt() != null) {
            record.setStartedAt(request.getStartedAt());
        }
        if (request.getEndedAt() != null) {
            record.setEndedAt(request.getEndedAt());
        }
        InterviewRecordEntity saved = recordRepository.save(record);
        return toRecordVO(saved);
    }

    @Override
    @Transactional
    public List<InterviewAnswerVO> saveAnswers(Long planId, InterviewAnswerBatchSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getPlanOrThrow(tenantId, planId);

        Set<Long> questionIds = request.getAnswers().stream().map(InterviewAnswerItemRequest::getQuestionId).collect(Collectors.toSet());
        List<InterviewQuestionEntity> questions = questionRepository.findByTenantIdAndPlanIdAndIdInAndDeletedFalse(tenantId, planId, questionIds);
        if (questions.size() != questionIds.size()) {
            throw new BusinessException(InterviewErrorCode.INVALID_REQUEST.code(), "Question does not belong to plan");
        }
        Map<Long, InterviewQuestionEntity> questionMap = questions.stream()
            .collect(Collectors.toMap(InterviewQuestionEntity::getId, item -> item));

        List<InterviewAnswerEntity> toSave = new ArrayList<>();
        for (InterviewAnswerItemRequest item : request.getAnswers()) {
            InterviewQuestionEntity question = questionMap.get(item.getQuestionId());
            InterviewAnswerEntity answer = answerRepository
                .findByTenantIdAndPlanIdAndQuestionIdAndDeletedFalse(tenantId, planId, item.getQuestionId())
                .orElseGet(InterviewAnswerEntity::new);
            answer.setPlanId(planId);
            answer.setQuestionId(question.getId());
            answer.setQuestionTextSnapshot(question.getQuestionText());
            answer.setCandidateAnswer(item.getCandidateAnswer());
            answer.setInterviewerNote(item.getInterviewerNote());
            answer.setAnsweredAt(item.getAnsweredAt() == null ? LocalDateTime.now() : item.getAnsweredAt());
            toSave.add(answer);
        }
        answerRepository.saveAll(toSave);

        return listAnswers(planId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewAnswerVO> listAnswers(Long planId) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getPlanOrThrow(tenantId, planId);

        List<InterviewQuestionEntity> questions = questionRepository.findByTenantIdAndPlanIdAndDeletedFalseOrderByQuestionNoAsc(tenantId, planId);
        List<InterviewAnswerEntity> answers = answerRepository.findByTenantIdAndPlanIdAndDeletedFalseOrderByAnsweredAtAsc(tenantId, planId);
        return toAnswerVOList(answers, questions);
    }

    @Override
    @Transactional
    public InterviewEvaluationVO evaluate(Long planId, InterviewEvaluateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        InterviewPlanEntity plan = supportService.getPlanOrThrow(tenantId, planId);
        if (!Set.of(InterviewPlanStatusEnum.COMPLETED, InterviewPlanStatusEnum.PENDING_EVALUATION, InterviewPlanStatusEnum.EVALUATED)
            .contains(plan.getPlanStatus())) {
            throw new BusinessException(InterviewErrorCode.INVALID_STATUS_TRANSITION.code(), "Plan must be COMPLETED or PENDING_EVALUATION for evaluation");
        }

        if (plan.getPlanStatus() == InterviewPlanStatusEnum.COMPLETED) {
            stateMachine.validateTransition(plan.getPlanStatus(), InterviewPlanStatusEnum.PENDING_EVALUATION);
            plan.setPlanStatus(InterviewPlanStatusEnum.PENDING_EVALUATION);
            planRepository.save(plan);
        }

        List<InterviewAnswerEntity> answers = answerRepository.findByTenantIdAndPlanIdAndDeletedFalse(tenantId, planId);
        if (answers.isEmpty()) {
            throw new BusinessException(InterviewErrorCode.INVALID_REQUEST.code(), "No answers to evaluate");
        }

        List<InterviewQuestionEntity> questions = questionRepository.findByTenantIdAndPlanIdAndDeletedFalseOrderByQuestionNoAsc(tenantId, planId);
        Map<Long, InterviewQuestionEntity> questionMap = questions.stream().collect(Collectors.toMap(InterviewQuestionEntity::getId, item -> item));
        Map<Long, InterviewAnswerEntity> answerByQuestionMap = answers.stream().collect(Collectors.toMap(InterviewAnswerEntity::getQuestionId, item -> item, (a, b) -> a));

        JobEntity job = supportService.getJobOrThrow(tenantId, plan.getJobId());
        JobRequirementEntity requirement = supportService.getJobRequirementOrNull(tenantId, plan.getJobId());
        CandidateEntity candidate = supportService.getCandidateOrThrow(tenantId, plan.getCandidateId());
        TalentProfileVersionEntity profileVersion = supportService.resolveTalentProfileVersionOrThrow(tenantId, plan.getJobId(), plan.getTalentProfileVersionId());

        List<Map<String, Object>> qaList = answers.stream().map(item -> {
            InterviewQuestionEntity question = questionMap.get(item.getQuestionId());
            Map<String, Object> data = new HashMap<>();
            data.put("questionId", item.getQuestionId());
            data.put("questionCategory", question == null ? null : question.getQuestionCategory().name());
            data.put("questionText", item.getQuestionTextSnapshot());
            data.put("candidateAnswer", item.getCandidateAnswer());
            data.put("interviewerNote", item.getInterviewerNote());
            return data;
        }).toList();

        String qaJson = supportService.writeValue(qaList);
        String model = isBlank(request.getModel()) ? promptService.evaluationDefaultModel() : request.getModel();
        Double temperature = request.getTemperature() == null ? promptService.evaluationDefaultTemperature() : request.getTemperature();
        Integer maxTokens = request.getMaxTokens() == null ? promptService.evaluationDefaultMaxTokens() : request.getMaxTokens();

        String systemPrompt = promptService.renderEvaluationSystemPrompt();
        String userPrompt = promptService.renderEvaluationUserPrompt(buildEvaluationPromptVars(job,
            requirement,
            candidate,
            profileVersion,
            qaJson,
            request.getCustomInstruction()));

        AiInterviewEvaluationResult aiResult = evaluationAdapter.evaluate(AiInterviewEvaluationCommand.builder()
            .model(model)
            .temperature(temperature)
            .maxTokens(maxTokens)
            .jobJson(buildJobJson(job, requirement))
            .talentProfileJson(profileVersion.getProfileContentJson())
            .candidateJson(buildCandidateJson(candidate))
            .qaJson(qaJson)
            .systemPrompt(systemPrompt)
            .userPrompt(userPrompt)
            .build());

        List<InterviewEvaluationEntity> oldEvaluations = evaluationRepository.findByTenantIdAndPlanIdAndDeletedFalse(tenantId, planId);
        oldEvaluations.forEach(item -> item.setDeleted(Boolean.TRUE));
        if (!oldEvaluations.isEmpty()) {
            evaluationRepository.saveAll(oldEvaluations);
        }

        List<InterviewEvaluationEntity> newEvaluations = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (AiInterviewEvaluationItem item : aiResult.getQuestionEvaluations()) {
            InterviewEvaluationEntity entity = new InterviewEvaluationEntity();
            entity.setPlanId(planId);
            entity.setAnswerId(answerByQuestionMap.get(item.getQuestionId()) == null ? null : answerByQuestionMap.get(item.getQuestionId()).getId());
            entity.setQuestionId(item.getQuestionId());
            entity.setEvaluationScope(InterviewEvaluationScopeEnum.QUESTION);
            entity.setAiScore(item.getScore());
            entity.setAiComment(item.getComment());
            entity.setStrengths(supportService.writeValue(item.getStrengths() == null ? List.of() : item.getStrengths()));
            entity.setRiskPoints(supportService.writeValue(item.getRiskPoints() == null ? List.of() : item.getRiskPoints()));
            entity.setModel(model);
            entity.setTemperature(BigDecimal.valueOf(temperature));
            entity.setMaxTokens(maxTokens);
            entity.setPromptTemplateKey(promptService.evaluationPromptTemplateKey());
            entity.setPromptTemplateVersion(promptService.evaluationPromptTemplateVersion());
            entity.setRequestPayload(aiResult.getRequestPayload());
            entity.setResponsePayload(aiResult.getResponsePayload());
            entity.setEvaluatedAt(now);
            entity.setFinalScore(item.getScore());
            entity.setFinalComment(item.getComment());
            newEvaluations.add(entity);
        }

        InterviewEvaluationEntity overall = new InterviewEvaluationEntity();
        overall.setPlanId(planId);
        overall.setEvaluationScope(InterviewEvaluationScopeEnum.OVERALL);
        overall.setAiScore(aiResult.getOverallScore());
        overall.setAiComment(aiResult.getOverallComment());
        overall.setStrengths(supportService.writeValue(aiResult.getOverallStrengths() == null ? List.of() : aiResult.getOverallStrengths()));
        overall.setRiskPoints(supportService.writeValue(aiResult.getOverallRiskPoints() == null ? List.of() : aiResult.getOverallRiskPoints()));
        overall.setRecommendation(aiResult.getRecommendation());
        overall.setModel(model);
        overall.setTemperature(BigDecimal.valueOf(temperature));
        overall.setMaxTokens(maxTokens);
        overall.setPromptTemplateKey(promptService.evaluationPromptTemplateKey());
        overall.setPromptTemplateVersion(promptService.evaluationPromptTemplateVersion());
        overall.setRequestPayload(aiResult.getRequestPayload());
        overall.setResponsePayload(aiResult.getResponsePayload());
        overall.setEvaluatedAt(now);
        overall.setFinalScore(aiResult.getOverallScore());
        overall.setFinalComment(aiResult.getOverallComment());
        overall.setFinalRecommendation(aiResult.getRecommendation());
        newEvaluations.add(overall);

        evaluationRepository.saveAll(newEvaluations);

        stateMachine.validateTransition(plan.getPlanStatus(), InterviewPlanStatusEnum.EVALUATED);
        plan.setPlanStatus(InterviewPlanStatusEnum.EVALUATED);
        plan.setFinalScore(overall.getFinalScore());
        plan.setFinalComment(overall.getFinalComment());
        plan.setFinalStrengths(overall.getStrengths());
        plan.setFinalRiskPoints(overall.getRiskPoints());
        plan.setFinalRecommendation(overall.getFinalRecommendation());
        plan.setManualAdjusted(Boolean.FALSE);
        plan.setAdjustedBy(null);
        plan.setAdjustedAt(null);
        planRepository.save(plan);

        auditLogService.record(BIZ_TYPE, String.valueOf(planId), "EVALUATE",
            "Evaluate interview answers", null,
            supportService.writeValue(Map.of("evaluationCount", newEvaluations.size(), "retryCount", aiResult.getRetryCount())));
        operationLogService.record("EVALUATE", BIZ_TYPE, String.valueOf(planId), "SUCCESS", "Evaluate interview answers");

        return getEvaluationInternal(tenantId, planId);
    }

    @Override
    @Transactional(readOnly = true)
    public InterviewEvaluationVO getEvaluation(Long planId) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getPlanOrThrow(tenantId, planId);
        return getEvaluationInternal(tenantId, planId);
    }

    @Override
    @Transactional
    public InterviewEvaluationVO adjustEvaluation(Long planId, InterviewEvaluationAdjustRequest request) {
        Long tenantId = supportService.requiredTenantId();
        InterviewPlanEntity plan = supportService.getPlanOrThrow(tenantId, planId);
        InterviewEvaluationEntity overall = evaluationRepository
            .findByTenantIdAndPlanIdAndEvaluationScopeAndDeletedFalse(tenantId, planId, InterviewEvaluationScopeEnum.OVERALL)
            .orElseThrow(() -> new BusinessException(InterviewErrorCode.EVALUATION_NOT_FOUND));

        overall.setManualScore(request.getManualScore());
        overall.setManualComment(request.getManualComment());
        overall.setManualRecommendation(request.getManualRecommendation());
        overall.setFinalScore(request.getManualScore() == null ? overall.getAiScore() : request.getManualScore());
        overall.setFinalComment(isBlank(request.getManualComment()) ? overall.getAiComment() : request.getManualComment());
        overall.setFinalRecommendation(isBlank(request.getManualRecommendation()) ? overall.getRecommendation() : request.getManualRecommendation());
        overall.setAdjustedBy(currentOperator());
        overall.setAdjustedAt(LocalDateTime.now());
        evaluationRepository.save(overall);

        if (plan.getPlanStatus() != InterviewPlanStatusEnum.EVALUATED) {
            stateMachine.validateTransition(plan.getPlanStatus(), InterviewPlanStatusEnum.EVALUATED);
            plan.setPlanStatus(InterviewPlanStatusEnum.EVALUATED);
        }

        plan.setFinalScore(overall.getFinalScore());
        plan.setFinalComment(overall.getFinalComment());
        plan.setFinalRecommendation(overall.getFinalRecommendation());
        plan.setFinalStrengths(supportService.writeValue(request.getManualStrengths() == null
            ? supportService.readList(overall.getStrengths()) : request.getManualStrengths()));
        plan.setFinalRiskPoints(supportService.writeValue(request.getManualRiskPoints() == null
            ? supportService.readList(overall.getRiskPoints()) : request.getManualRiskPoints()));
        plan.setManualAdjusted(Boolean.TRUE);
        plan.setAdjustedBy(currentOperator());
        plan.setAdjustedAt(LocalDateTime.now());
        planRepository.save(plan);

        operationLogService.record("ADJUST_EVALUATION", BIZ_TYPE, String.valueOf(planId), "SUCCESS", "Adjust interview evaluation");
        return getEvaluationInternal(tenantId, planId);
    }

    private Map<String, Integer> resolveQuestionConfig(InterviewQuestionGenerateRequest request) {
        int total = request.getTotalQuestionCount() == null ? 10 : request.getTotalQuestionCount();

        Integer basic = request.getBasicCount();
        Integer professional = request.getProfessionalCount();
        Integer project = request.getProjectExperienceCount();
        Integer behavioral = request.getBehavioralCount();
        Integer management = request.getManagementCount();

        if (basic == null && professional == null && project == null && behavioral == null && management == null) {
            basic = 2;
            professional = 3;
            project = 2;
            behavioral = 2;
            management = 1;
        } else {
            basic = basic == null ? 0 : basic;
            professional = professional == null ? 0 : professional;
            project = project == null ? 0 : project;
            behavioral = behavioral == null ? 0 : behavioral;
            management = management == null ? 0 : management;
            int sum = basic + professional + project + behavioral + management;
            if (sum <= 0) {
                throw new BusinessException(InterviewErrorCode.INVALID_REQUEST.code(), "Question count cannot all be zero");
            }
            if (sum != total) {
                throw new BusinessException(InterviewErrorCode.INVALID_REQUEST.code(), "Question category count sum must equal totalQuestionCount");
            }
        }

        Map<String, Integer> config = new HashMap<>();
        config.put("totalQuestionCount", total);
        config.put("basicCount", basic);
        config.put("professionalCount", professional);
        config.put("projectExperienceCount", project);
        config.put("behavioralCount", behavioral);
        config.put("managementCount", management);
        return config;
    }

    private Map<String, String> buildQuestionPromptVars(JobEntity job,
                                                         JobRequirementEntity requirement,
                                                         CandidateEntity candidate,
                                                         TalentProfileVersionEntity profileVersion,
                                                         ResumeParseResultEntity parseResult,
                                                         String questionConfigJson,
                                                         String customInstruction) {
        Map<String, String> vars = new HashMap<>();
        vars.put("jobJson", buildJobJson(job, requirement));
        vars.put("talentProfileJson", profileVersion.getProfileContentJson());
        vars.put("candidateJson", buildCandidateJson(candidate));
        vars.put("resumeJson", buildResumeJson(parseResult));
        vars.put("questionConfigJson", questionConfigJson);
        vars.put("customInstruction", customInstruction == null ? "" : customInstruction);
        return vars;
    }

    private Map<String, String> buildEvaluationPromptVars(JobEntity job,
                                                           JobRequirementEntity requirement,
                                                           CandidateEntity candidate,
                                                           TalentProfileVersionEntity profileVersion,
                                                           String qaJson,
                                                           String customInstruction) {
        Map<String, String> vars = new HashMap<>();
        vars.put("jobJson", buildJobJson(job, requirement));
        vars.put("talentProfileJson", profileVersion.getProfileContentJson());
        vars.put("candidateJson", buildCandidateJson(candidate));
        vars.put("qaJson", qaJson);
        vars.put("customInstruction", customInstruction == null ? "" : customInstruction);
        return vars;
    }

    private String buildJobJson(JobEntity job, JobRequirementEntity requirement) {
        Map<String, Object> map = new HashMap<>();
        map.put("jobId", job.getId());
        map.put("jobCode", job.getJobCode());
        map.put("jobName", job.getJobName());
        map.put("department", job.getDepartment());
        map.put("employmentType", job.getEmploymentType() == null ? null : job.getEmploymentType().name());
        map.put("workLocation", job.getWorkLocation());
        map.put("headcount", job.getHeadcount());
        if (requirement != null) {
            map.put("educationRequirement", requirement.getEducationRequirement() == null ? null : requirement.getEducationRequirement().name());
            map.put("majorRequirement", requirement.getMajorRequirement());
            map.put("experienceMinYears", requirement.getExperienceMinYears());
            map.put("experienceMaxYears", requirement.getExperienceMaxYears());
            map.put("skillRequirements", supportService.readList(requirement.getSkillRequirements()));
            map.put("certificateRequirements", supportService.readList(requirement.getCertificateRequirements()));
            map.put("softSkillRequirements", supportService.readList(requirement.getSoftSkillRequirements()));
            map.put("salaryMin", requirement.getSalaryMin());
            map.put("salaryMax", requirement.getSalaryMax());
            map.put("salaryCurrency", requirement.getSalaryCurrency());
        }
        return supportService.writeValue(map);
    }

    private String buildCandidateJson(CandidateEntity candidate) {
        Map<String, Object> map = new HashMap<>();
        map.put("candidateId", candidate.getId());
        map.put("candidateName", candidate.getCandidateName());
        map.put("gender", candidate.getGender());
        map.put("phone", candidate.getPhone());
        map.put("email", candidate.getEmail());
        map.put("sourceChannel", candidate.getSourceChannel());
        map.put("currentCompany", candidate.getCurrentCompany());
        map.put("currentTitle", candidate.getCurrentTitle());
        map.put("totalWorkYears", candidate.getTotalWorkYears());
        map.put("highestEducation", candidate.getHighestEducation());
        return supportService.writeValue(map);
    }

    private String buildResumeJson(ResumeParseResultEntity parseResult) {
        Map<String, Object> map = new HashMap<>();
        map.put("resumeParseResultId", parseResult.getId());
        map.put("parsedAt", parseResult.getParsedAt());
        map.put("rawText", parseResult.getRawText());
        map.put("structuredJson", parseResult.getStructuredJson());
        return supportService.writeValue(map);
    }

    private InterviewQuestionCategoryEnum parseCategory(String category) {
        if (category == null || category.isBlank()) {
            return InterviewQuestionCategoryEnum.BASIC;
        }
        try {
            return InterviewQuestionCategoryEnum.valueOf(category.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return InterviewQuestionCategoryEnum.BASIC;
        }
    }

    private InterviewPlanVO toPlanVO(InterviewPlanEntity entity, String candidateName) {
        InterviewPlanVO vo = new InterviewPlanVO();
        vo.setId(entity.getId());
        vo.setPlanName(entity.getPlanName());
        vo.setJobId(entity.getJobId());
        vo.setCandidateId(entity.getCandidateId());
        vo.setCandidateName(candidateName == null ? "" : candidateName);
        vo.setTalentProfileVersionId(entity.getTalentProfileVersionId());
        vo.setResumeParseResultId(entity.getResumeParseResultId());
        vo.setPlanStatus(entity.getPlanStatus().name());
        vo.setScheduledStartAt(entity.getScheduledStartAt());
        vo.setScheduledEndAt(entity.getScheduledEndAt());
        vo.setStartedAt(entity.getStartedAt());
        vo.setEndedAt(entity.getEndedAt());
        vo.setFinalScore(entity.getFinalScore());
        vo.setFinalComment(entity.getFinalComment());
        vo.setFinalStrengths(supportService.readList(entity.getFinalStrengths()));
        vo.setFinalRiskPoints(supportService.readList(entity.getFinalRiskPoints()));
        vo.setFinalRecommendation(entity.getFinalRecommendation());
        vo.setManualAdjusted(entity.getManualAdjusted());
        vo.setAdjustedBy(entity.getAdjustedBy());
        vo.setAdjustedAt(entity.getAdjustedAt());
        vo.setRemark(entity.getRemark());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private InterviewQuestionVO toQuestionVO(InterviewQuestionEntity entity) {
        InterviewQuestionVO vo = new InterviewQuestionVO();
        vo.setId(entity.getId());
        vo.setPlanId(entity.getPlanId());
        vo.setQuestionNo(entity.getQuestionNo());
        vo.setQuestionCategory(entity.getQuestionCategory().name());
        vo.setQuestionText(entity.getQuestionText());
        vo.setExpectedPoints(supportService.readList(entity.getExpectedPoints()));
        vo.setSourceType(entity.getSourceType().name());
        vo.setActive(entity.getActive());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private InterviewRecordVO toRecordVO(InterviewRecordEntity entity) {
        InterviewRecordVO vo = new InterviewRecordVO();
        vo.setId(entity.getId());
        vo.setPlanId(entity.getPlanId());
        vo.setRecordStatus(entity.getRecordStatus().name());
        vo.setInterviewer(entity.getInterviewer());
        vo.setInterviewMode(entity.getInterviewMode());
        vo.setRecordSummary(entity.getRecordSummary());
        vo.setStartedAt(entity.getStartedAt());
        vo.setEndedAt(entity.getEndedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private List<InterviewAnswerVO> toAnswerVOList(List<InterviewAnswerEntity> answers,
                                                    List<InterviewQuestionEntity> questions) {
        Map<Long, InterviewQuestionEntity> questionMap = questions.stream()
            .collect(Collectors.toMap(InterviewQuestionEntity::getId, item -> item, (a, b) -> a));
        return answers.stream().map(item -> {
            InterviewQuestionEntity question = questionMap.get(item.getQuestionId());
            InterviewAnswerVO vo = new InterviewAnswerVO();
            vo.setId(item.getId());
            vo.setPlanId(item.getPlanId());
            vo.setQuestionId(item.getQuestionId());
            vo.setQuestionCategory(question == null ? null : question.getQuestionCategory().name());
            vo.setQuestionNo(question == null ? null : question.getQuestionNo());
            vo.setQuestionTextSnapshot(item.getQuestionTextSnapshot());
            vo.setCandidateAnswer(item.getCandidateAnswer());
            vo.setInterviewerNote(item.getInterviewerNote());
            vo.setAnsweredAt(item.getAnsweredAt());
            vo.setUpdatedAt(item.getUpdatedAt());
            return vo;
        }).toList();
    }

    private InterviewEvaluationVO getEvaluationInternal(Long tenantId, Long planId) {
        List<InterviewEvaluationEntity> evaluations = evaluationRepository.findByTenantIdAndPlanIdAndDeletedFalse(tenantId, planId);

        InterviewEvaluationVO vo = new InterviewEvaluationVO();
        vo.setPlanId(planId);

        List<InterviewQuestionEvaluationVO> questionEvaluations = evaluations.stream()
            .filter(item -> item.getEvaluationScope() == InterviewEvaluationScopeEnum.QUESTION)
            .sorted(Comparator.comparing(item -> item.getQuestionId() == null ? 0L : item.getQuestionId()))
            .map(item -> {
                InterviewQuestionEvaluationVO q = new InterviewQuestionEvaluationVO();
                q.setEvaluationId(item.getId());
                q.setAnswerId(item.getAnswerId());
                q.setQuestionId(item.getQuestionId());
                q.setAiScore(item.getAiScore());
                q.setAiComment(item.getAiComment());
                q.setStrengths(supportService.readList(item.getStrengths()));
                q.setRiskPoints(supportService.readList(item.getRiskPoints()));
                q.setFinalScore(item.getFinalScore() == null ? item.getAiScore() : item.getFinalScore());
                q.setFinalComment(item.getFinalComment() == null ? item.getAiComment() : item.getFinalComment());
                return q;
            }).toList();
        vo.setQuestionEvaluations(questionEvaluations);

        InterviewEvaluationEntity overallEntity = evaluations.stream()
            .filter(item -> item.getEvaluationScope() == InterviewEvaluationScopeEnum.OVERALL)
            .findFirst().orElse(null);

        if (overallEntity != null) {
            InterviewOverallEvaluationVO overall = new InterviewOverallEvaluationVO();
            overall.setEvaluationId(overallEntity.getId());
            overall.setAiScore(overallEntity.getAiScore());
            overall.setAiComment(overallEntity.getAiComment());
            overall.setStrengths(supportService.readList(overallEntity.getStrengths()));
            overall.setRiskPoints(supportService.readList(overallEntity.getRiskPoints()));
            overall.setAiRecommendation(overallEntity.getRecommendation());
            overall.setManualScore(overallEntity.getManualScore());
            overall.setManualComment(overallEntity.getManualComment());
            overall.setManualRecommendation(overallEntity.getManualRecommendation());
            overall.setFinalScore(overallEntity.getFinalScore() == null ? overallEntity.getAiScore() : overallEntity.getFinalScore());
            overall.setFinalComment(overallEntity.getFinalComment() == null ? overallEntity.getAiComment() : overallEntity.getFinalComment());
            overall.setFinalRecommendation(overallEntity.getFinalRecommendation() == null
                ? overallEntity.getRecommendation() : overallEntity.getFinalRecommendation());
            overall.setEvaluatedAt(overallEntity.getEvaluatedAt());
            overall.setAdjustedAt(overallEntity.getAdjustedAt());
            vo.setOverall(overall);
        }

        return vo;
    }

    private Map<Long, String> loadCandidateNameMap(Long tenantId, Set<Long> candidateIds) {
        if (candidateIds == null || candidateIds.isEmpty()) {
            return Map.of();
        }
        return candidateRepository.findByTenantIdAndIdInAndDeletedFalse(tenantId, candidateIds)
            .stream().collect(Collectors.toMap(CandidateEntity::getId, CandidateEntity::getCandidateName));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String currentOperator() {
        String userId = UserContextHolder.getUserId();
        return Objects.requireNonNullElse(userId, "system");
    }

    private String resolvePlanName(String inputName, String candidateName) {
        if (!isBlank(inputName)) {
            return inputName;
        }
        String suffix = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now());
        return "Interview_" + (candidateName == null ? "candidate" : candidateName) + "_" + suffix;
    }
}
