package com.recruitment.system.exam.service;

import com.recruitment.system.common.context.UserContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.exam.adapter.AiExamPaperGenerateAdapter;
import com.recruitment.system.exam.adapter.AiExamPaperGenerateCommand;
import com.recruitment.system.exam.adapter.AiExamPaperGenerateResult;
import com.recruitment.system.exam.adapter.AiExamQuestionItem;
import com.recruitment.system.exam.adapter.AiSubjectiveEvaluateAdapter;
import com.recruitment.system.exam.adapter.AiSubjectiveEvaluateCommand;
import com.recruitment.system.exam.adapter.AiSubjectiveEvaluateResult;
import com.recruitment.system.exam.adapter.AiSubjectiveQuestionEvaluation;
import com.recruitment.system.exam.dto.ExamAnswerBatchSaveRequest;
import com.recruitment.system.exam.dto.ExamAnswerItemSaveRequest;
import com.recruitment.system.exam.dto.ExamAnswerSheetCreateRequest;
import com.recruitment.system.exam.dto.ExamPaperGenerateRequest;
import com.recruitment.system.exam.dto.ExamQuestionCreateRequest;
import com.recruitment.system.exam.dto.ExamQuestionUpdateRequest;
import com.recruitment.system.exam.dto.ExamReviewItemRequest;
import com.recruitment.system.exam.dto.ExamScoreReviewRequest;
import com.recruitment.system.exam.dto.ExamSubmitRequest;
import com.recruitment.system.exam.entity.ExamAnswerItemEntity;
import com.recruitment.system.exam.entity.ExamAnswerSheetEntity;
import com.recruitment.system.exam.entity.ExamPaperEntity;
import com.recruitment.system.exam.entity.ExamQuestionEntity;
import com.recruitment.system.exam.entity.ExamScoreResultEntity;
import com.recruitment.system.exam.enums.ExamAnswerSheetStatusEnum;
import com.recruitment.system.exam.enums.ExamErrorCode;
import com.recruitment.system.exam.enums.ExamPaperStatusEnum;
import com.recruitment.system.exam.enums.ExamQuestionSourceEnum;
import com.recruitment.system.exam.enums.ExamQuestionTypeEnum;
import com.recruitment.system.exam.repository.ExamAnswerItemRepository;
import com.recruitment.system.exam.repository.ExamAnswerSheetRepository;
import com.recruitment.system.exam.repository.ExamPaperRepository;
import com.recruitment.system.exam.repository.ExamQuestionRepository;
import com.recruitment.system.exam.repository.ExamScoreResultRepository;
import com.recruitment.system.exam.vo.ExamAnswerItemVO;
import com.recruitment.system.exam.vo.ExamAnswerSheetDetailVO;
import com.recruitment.system.exam.vo.ExamAnswerSheetVO;
import com.recruitment.system.exam.vo.ExamPaperDetailVO;
import com.recruitment.system.exam.vo.ExamPaperVO;
import com.recruitment.system.exam.vo.ExamQuestionScoreVO;
import com.recruitment.system.exam.vo.ExamQuestionVO;
import com.recruitment.system.exam.vo.ExamScoreResultVO;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.job.entity.JobRequirementEntity;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ExamServiceImpl implements ExamService {

    private static final String BIZ_TYPE = "AI_EXAM";

    private final ExamSupportService supportService;
    private final ExamPromptService promptService;
    private final AiExamPaperGenerateAdapter paperGenerateAdapter;
    private final AiSubjectiveEvaluateAdapter subjectiveEvaluateAdapter;
    private final ExamPaperRepository paperRepository;
    private final ExamQuestionRepository questionRepository;
    private final ExamAnswerSheetRepository answerSheetRepository;
    private final ExamAnswerItemRepository answerItemRepository;
    private final ExamScoreResultRepository scoreResultRepository;
    private final CandidateRepository candidateRepository;
    private final AuditLogService auditLogService;
    private final OperationLogService operationLogService;

    public ExamServiceImpl(ExamSupportService supportService,
                           ExamPromptService promptService,
                           AiExamPaperGenerateAdapter paperGenerateAdapter,
                           AiSubjectiveEvaluateAdapter subjectiveEvaluateAdapter,
                           ExamPaperRepository paperRepository,
                           ExamQuestionRepository questionRepository,
                           ExamAnswerSheetRepository answerSheetRepository,
                           ExamAnswerItemRepository answerItemRepository,
                           ExamScoreResultRepository scoreResultRepository,
                           CandidateRepository candidateRepository,
                           AuditLogService auditLogService,
                           OperationLogService operationLogService) {
        this.supportService = supportService;
        this.promptService = promptService;
        this.paperGenerateAdapter = paperGenerateAdapter;
        this.subjectiveEvaluateAdapter = subjectiveEvaluateAdapter;
        this.paperRepository = paperRepository;
        this.questionRepository = questionRepository;
        this.answerSheetRepository = answerSheetRepository;
        this.answerItemRepository = answerItemRepository;
        this.scoreResultRepository = scoreResultRepository;
        this.candidateRepository = candidateRepository;
        this.auditLogService = auditLogService;
        this.operationLogService = operationLogService;
    }

    @Override
    @Transactional
    public ExamPaperVO generatePaper(ExamPaperGenerateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        JobEntity job = supportService.getJobOrThrow(tenantId, request.getJobId());
        JobRequirementEntity requirement = supportService.getJobRequirementOrNull(tenantId, request.getJobId());
        TalentProfileVersionEntity profileVersion = supportService.resolveProfileVersionOrThrow(tenantId, request.getJobId(), request.getTalentProfileVersionId());

        Map<String, Object> paperConfig = buildPaperConfig(request);
        if (((Number) paperConfig.get("totalQuestionCount")).intValue() <= 0) {
            throw new BusinessException(ExamErrorCode.INVALID_REQUEST.code(), "At least one question is required");
        }

        String model = isBlank(request.getModel()) ? promptService.paperDefaultModel() : request.getModel();
        Double temperature = request.getTemperature() == null ? promptService.paperDefaultTemperature() : request.getTemperature();
        Integer maxTokens = request.getMaxTokens() == null ? promptService.paperDefaultMaxTokens() : request.getMaxTokens();

        String jobJson = buildJobJson(job, requirement);
        String configJson = supportService.writeValue(paperConfig);

        String systemPrompt = promptService.renderPaperSystemPrompt();
        String userPrompt = promptService.renderPaperUserPrompt(Map.of(
            "jobJson", jobJson,
            "talentProfileJson", profileVersion.getProfileContentJson(),
            "paperConfigJson", configJson,
            "customInstruction", request.getCustomInstruction() == null ? "" : request.getCustomInstruction()
        ));

        AiExamPaperGenerateResult aiResult = paperGenerateAdapter.generate(AiExamPaperGenerateCommand.builder()
            .model(model)
            .temperature(temperature)
            .maxTokens(maxTokens)
            .jobJson(jobJson)
            .talentProfileJson(profileVersion.getProfileContentJson())
            .paperConfigJson(configJson)
            .systemPrompt(systemPrompt)
            .userPrompt(userPrompt)
            .build());

        if (aiResult.getQuestions() == null || aiResult.getQuestions().isEmpty()) {
            throw new BusinessException(ExamErrorCode.AI_PAPER_GENERATE_FAILED.code(), "No question generated");
        }

        ExamPaperEntity paper = new ExamPaperEntity();
        paper.setPaperName(resolvePaperName(request.getPaperName(), job.getJobName()));
        paper.setJobId(request.getJobId());
        paper.setTalentProfileVersionId(profileVersion.getId());
        paper.setPaperStatus(ExamPaperStatusEnum.DRAFT);
        paper.setQuestionCount(aiResult.getQuestions().size());
        paper.setPassScore(request.getPassScore() == null ? BigDecimal.ZERO : request.getPassScore());
        paper.setObjectiveTotalScore(BigDecimal.ZERO);
        paper.setSubjectiveTotalScore(BigDecimal.ZERO);
        paper.setTotalScore(BigDecimal.ZERO);
        paper.setRemark(request.getCustomInstruction());
        ExamPaperEntity savedPaper = paperRepository.save(paper);

        List<ExamQuestionEntity> questionEntities = new ArrayList<>();
        int no = 1;
        for (AiExamQuestionItem item : aiResult.getQuestions()) {
            ExamQuestionTypeEnum questionType = parseQuestionType(item.getQuestionType());
            ExamQuestionEntity entity = new ExamQuestionEntity();
            entity.setPaperId(savedPaper.getId());
            entity.setQuestionNo(no++);
            entity.setQuestionType(questionType);
            entity.setQuestionStem(item.getQuestionStem());
            entity.setOptionJson(supportService.writeValue(item.getOptions() == null ? List.of() : item.getOptions()));
            entity.setCorrectAnswer(supportService.writeValue(item.getCorrectAnswer() == null ? List.of() : item.getCorrectAnswer()));
            entity.setReferenceAnswer(item.getReferenceAnswer());
            entity.setKnowledgePoints(supportService.writeValue(item.getKnowledgePoints() == null ? List.of() : item.getKnowledgePoints()));
            entity.setQuestionScore(resolveQuestionScore(questionType, request));
            entity.setSourceType(ExamQuestionSourceEnum.AI);
            entity.setActive(Boolean.TRUE);
            questionEntities.add(entity);
        }
        questionRepository.saveAll(questionEntities);

        refreshPaperStats(tenantId, savedPaper.getId(), request.getPassScore());

        auditLogService.record(BIZ_TYPE, String.valueOf(savedPaper.getId()), "GENERATE_PAPER",
            "Generate exam paper", null, supportService.writeValue(Map.of("questionCount", questionEntities.size())));
        operationLogService.record("GENERATE_PAPER", BIZ_TYPE, String.valueOf(savedPaper.getId()), "SUCCESS", "Generate exam paper");

        return toPaperVO(supportService.getPaperOrThrow(tenantId, savedPaper.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamPaperVO> listPapers() {
        Long tenantId = supportService.requiredTenantId();
        return paperRepository.findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(tenantId).stream().map(this::toPaperVO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ExamPaperDetailVO getPaperDetail(Long paperId) {
        Long tenantId = supportService.requiredTenantId();
        ExamPaperEntity paper = supportService.getPaperOrThrow(tenantId, paperId);
        List<ExamQuestionEntity> questions = questionRepository.findByTenantIdAndPaperIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(tenantId, paperId, Boolean.TRUE);
        List<ExamAnswerSheetEntity> sheets = answerSheetRepository.findByTenantIdAndPaperIdAndDeletedFalseOrderByCreatedAtDesc(tenantId, paperId);

        Map<Long, String> candidateNameMap = loadCandidateNameMap(tenantId, sheets.stream().map(ExamAnswerSheetEntity::getCandidateId).collect(Collectors.toSet()));

        ExamPaperDetailVO vo = new ExamPaperDetailVO();
        vo.setPaper(toPaperVO(paper));
        vo.setQuestions(questions.stream().map(this::toQuestionVO).toList());
        vo.setAnswerSheets(sheets.stream().map(item -> toAnswerSheetVO(item, candidateNameMap.get(item.getCandidateId()))).toList());
        return vo;
    }

    @Override
    @Transactional
    public ExamQuestionVO addQuestion(Long paperId, ExamQuestionCreateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getPaperOrThrow(tenantId, paperId);

        int maxNo = questionRepository.findByTenantIdAndPaperIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(tenantId, paperId, Boolean.TRUE)
            .stream().map(ExamQuestionEntity::getQuestionNo).max(Integer::compareTo).orElse(0);

        ExamQuestionEntity entity = new ExamQuestionEntity();
        entity.setPaperId(paperId);
        entity.setQuestionNo(maxNo + 1);
        entity.setQuestionType(request.getQuestionType());
        entity.setQuestionStem(request.getQuestionStem());
        entity.setOptionJson(supportService.writeValue(request.getOptions() == null ? List.of() : request.getOptions()));
        entity.setCorrectAnswer(supportService.writeValue(request.getCorrectAnswer() == null ? List.of() : request.getCorrectAnswer()));
        entity.setReferenceAnswer(request.getReferenceAnswer());
        entity.setKnowledgePoints(supportService.writeValue(request.getKnowledgePoints() == null ? List.of() : request.getKnowledgePoints()));
        entity.setQuestionScore(request.getQuestionScore());
        entity.setSourceType(ExamQuestionSourceEnum.MANUAL);
        entity.setActive(Boolean.TRUE);
        ExamQuestionEntity saved = questionRepository.save(entity);

        refreshPaperStats(tenantId, paperId, null);
        return toQuestionVO(saved);
    }

    @Override
    @Transactional
    public ExamQuestionVO updateQuestion(Long questionId, ExamQuestionUpdateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        ExamQuestionEntity question = supportService.getQuestionOrThrow(tenantId, questionId);

        question.setQuestionType(request.getQuestionType());
        question.setQuestionStem(request.getQuestionStem());
        question.setOptionJson(supportService.writeValue(request.getOptions() == null ? List.of() : request.getOptions()));
        question.setCorrectAnswer(supportService.writeValue(request.getCorrectAnswer() == null ? List.of() : request.getCorrectAnswer()));
        question.setReferenceAnswer(request.getReferenceAnswer());
        question.setKnowledgePoints(supportService.writeValue(request.getKnowledgePoints() == null ? List.of() : request.getKnowledgePoints()));
        question.setQuestionScore(request.getQuestionScore());
        questionRepository.save(question);

        refreshPaperStats(tenantId, question.getPaperId(), null);
        return toQuestionVO(question);
    }

    @Override
    @Transactional
    public void deleteQuestion(Long questionId) {
        Long tenantId = supportService.requiredTenantId();
        ExamQuestionEntity question = supportService.getQuestionOrThrow(tenantId, questionId);
        question.setActive(Boolean.FALSE);
        questionRepository.save(question);
        refreshPaperStats(tenantId, question.getPaperId(), null);
    }

    @Override
    @Transactional
    public ExamAnswerSheetVO createAnswerSheet(Long paperId, ExamAnswerSheetCreateRequest request) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getPaperOrThrow(tenantId, paperId);
        CandidateEntity candidate = supportService.getCandidateOrThrow(tenantId, request.getCandidateId());

        ExamAnswerSheetEntity sheet = new ExamAnswerSheetEntity();
        sheet.setPaperId(paperId);
        sheet.setCandidateId(request.getCandidateId());
        sheet.setSheetStatus(ExamAnswerSheetStatusEnum.IN_PROGRESS);
        sheet.setStartedAt(LocalDateTime.now());
        ExamAnswerSheetEntity saved = answerSheetRepository.save(sheet);
        return toAnswerSheetVO(saved, candidate.getCandidateName());
    }

    @Override
    @Transactional(readOnly = true)
    public ExamAnswerSheetDetailVO getAnswerSheetDetail(Long sheetId) {
        Long tenantId = supportService.requiredTenantId();
        ExamAnswerSheetEntity sheet = supportService.getAnswerSheetOrThrow(tenantId, sheetId);
        ExamPaperEntity paper = supportService.getPaperOrThrow(tenantId, sheet.getPaperId());
        CandidateEntity candidate = supportService.getCandidateOrThrow(tenantId, sheet.getCandidateId());

        List<ExamQuestionEntity> questions = questionRepository.findByTenantIdAndPaperIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(tenantId, sheet.getPaperId(), Boolean.TRUE);
        List<ExamAnswerItemEntity> answers = answerItemRepository.findByTenantIdAndAnswerSheetIdAndDeletedFalse(tenantId, sheetId);

        ExamAnswerSheetDetailVO vo = new ExamAnswerSheetDetailVO();
        vo.setSheet(toAnswerSheetVO(sheet, candidate.getCandidateName()));
        vo.setQuestions(questions.stream().map(this::toQuestionVO).toList());
        vo.setAnswers(answers.stream().map(this::toAnswerItemVO).toList());
        vo.setScoreResult(scoreResultRepository.findByTenantIdAndAnswerSheetIdAndDeletedFalse(tenantId, sheetId)
            .map(result -> toScoreResultVO(tenantId, result, answers, questions)).orElse(null));
        return vo;
    }

    @Override
    @Transactional
    public List<ExamAnswerItemVO> saveAnswers(Long sheetId, ExamAnswerBatchSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        ExamAnswerSheetEntity sheet = supportService.getAnswerSheetOrThrow(tenantId, sheetId);
        if (sheet.getSheetStatus() != ExamAnswerSheetStatusEnum.IN_PROGRESS) {
            throw new BusinessException(ExamErrorCode.INVALID_SHEET_STATUS.code(), "Only IN_PROGRESS sheet can save answers");
        }

        List<ExamQuestionEntity> questions = questionRepository.findByTenantIdAndPaperIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(tenantId, sheet.getPaperId(), Boolean.TRUE);
        Map<Long, ExamQuestionEntity> questionMap = questions.stream().collect(Collectors.toMap(ExamQuestionEntity::getId, item -> item));

        List<ExamAnswerItemEntity> entities = new ArrayList<>();
        for (ExamAnswerItemSaveRequest item : request.getAnswers()) {
            ExamQuestionEntity question = questionMap.get(item.getQuestionId());
            if (question == null) {
                throw new BusinessException(ExamErrorCode.INVALID_REQUEST.code(), "Question does not belong to paper");
            }

            ExamAnswerItemEntity answer = answerItemRepository
                .findByTenantIdAndAnswerSheetIdAndQuestionIdAndDeletedFalse(tenantId, sheetId, item.getQuestionId())
                .orElseGet(ExamAnswerItemEntity::new);
            answer.setAnswerSheetId(sheetId);
            answer.setQuestionId(question.getId());
            answer.setQuestionType(question.getQuestionType());
            answer.setQuestionStemSnapshot(question.getQuestionStem());
            answer.setAnswerContent(item.getAnswerContent());
            answer.setReviewed(Boolean.FALSE);
            entities.add(answer);
        }
        answerItemRepository.saveAll(entities);
        return answerItemRepository.findByTenantIdAndAnswerSheetIdAndDeletedFalse(tenantId, sheetId).stream().map(this::toAnswerItemVO).toList();
    }

    @Override
    @Transactional
    public ExamScoreResultVO submitAndGrade(Long sheetId, ExamSubmitRequest request) {
        Long tenantId = supportService.requiredTenantId();
        ExamAnswerSheetEntity sheet = supportService.getAnswerSheetOrThrow(tenantId, sheetId);
        if (sheet.getSheetStatus() != ExamAnswerSheetStatusEnum.IN_PROGRESS) {
            throw new BusinessException(ExamErrorCode.INVALID_SHEET_STATUS.code(), "Only IN_PROGRESS sheet can submit");
        }

        ExamPaperEntity paper = supportService.getPaperOrThrow(tenantId, sheet.getPaperId());
        JobEntity job = supportService.getJobOrThrow(tenantId, paper.getJobId());
        JobRequirementEntity requirement = supportService.getJobRequirementOrNull(tenantId, paper.getJobId());
        TalentProfileVersionEntity profileVersion = supportService.resolveProfileVersionOrThrow(tenantId, paper.getJobId(), paper.getTalentProfileVersionId());

        List<ExamQuestionEntity> questions = questionRepository.findByTenantIdAndPaperIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(tenantId, paper.getId(), Boolean.TRUE);
        Map<Long, ExamQuestionEntity> questionMap = questions.stream().collect(Collectors.toMap(ExamQuestionEntity::getId, item -> item));

        List<ExamAnswerItemEntity> items = answerItemRepository.findByTenantIdAndAnswerSheetIdAndDeletedFalse(tenantId, sheetId);
        if (items.isEmpty()) {
            throw new BusinessException(ExamErrorCode.INVALID_REQUEST.code(), "No answers submitted");
        }

        BigDecimal objectiveTotal = BigDecimal.ZERO;
        BigDecimal subjectiveTotal = BigDecimal.ZERO;
        Set<String> weakPoints = new HashSet<>();

        List<Map<String, Object>> subjectiveQa = new ArrayList<>();
        for (ExamAnswerItemEntity item : items) {
            ExamQuestionEntity question = questionMap.get(item.getQuestionId());
            if (question == null) {
                continue;
            }
            if (isObjectiveQuestion(question.getQuestionType())) {
                boolean correct = objectiveAnswerCorrect(question, item.getAnswerContent());
                item.setIsCorrect(correct);
                BigDecimal score = correct ? question.getQuestionScore() : BigDecimal.ZERO;
                item.setObjectiveScore(score);
                item.setSubjectiveAiScore(null);
                item.setSubjectiveAiComment(null);
                item.setFinalScore(score);
                objectiveTotal = objectiveTotal.add(score);
                if (!correct) {
                    weakPoints.addAll(supportService.readList(question.getKnowledgePoints()));
                }
            } else {
                Map<String, Object> qa = new HashMap<>();
                qa.put("questionId", question.getId());
                qa.put("questionStem", question.getQuestionStem());
                qa.put("referenceAnswer", question.getReferenceAnswer());
                qa.put("questionScore", question.getQuestionScore());
                qa.put("answerContent", item.getAnswerContent());
                subjectiveQa.add(qa);
            }
        }

        String aiComment = "";
        String aiRecommendation = "FAIL";
        String aiRequestPayload = null;
        String aiResponsePayload = null;

        if (!subjectiveQa.isEmpty()) {
            String qaJson = supportService.writeValue(subjectiveQa);
            String model = isBlank(request.getModel()) ? promptService.subjectiveDefaultModel() : request.getModel();
            Double temperature = request.getTemperature() == null ? promptService.subjectiveDefaultTemperature() : request.getTemperature();
            Integer maxTokens = request.getMaxTokens() == null ? promptService.subjectiveDefaultMaxTokens() : request.getMaxTokens();

            String systemPrompt = promptService.renderSubjectiveSystemPrompt();
            String userPrompt = promptService.renderSubjectiveUserPrompt(Map.of(
                "jobJson", buildJobJson(job, requirement),
                "talentProfileJson", profileVersion.getProfileContentJson(),
                "qaJson", qaJson,
                "customInstruction", request.getCustomInstruction() == null ? "" : request.getCustomInstruction()
            ));

            AiSubjectiveEvaluateResult aiResult = subjectiveEvaluateAdapter.evaluate(AiSubjectiveEvaluateCommand.builder()
                .model(model)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .jobJson(buildJobJson(job, requirement))
                .talentProfileJson(profileVersion.getProfileContentJson())
                .qaJson(qaJson)
                .systemPrompt(systemPrompt)
                .userPrompt(userPrompt)
                .build());

            Map<Long, AiSubjectiveQuestionEvaluation> evalMap = aiResult.getSubjectiveEvaluations().stream()
                .collect(Collectors.toMap(AiSubjectiveQuestionEvaluation::getQuestionId, it -> it, (a, b) -> a));

            for (ExamAnswerItemEntity item : items) {
                ExamQuestionEntity question = questionMap.get(item.getQuestionId());
                if (question == null || isObjectiveQuestion(question.getQuestionType())) {
                    continue;
                }

                AiSubjectiveQuestionEvaluation evaluation = evalMap.get(question.getId());
                if (evaluation == null) {
                    item.setSubjectiveAiScore(BigDecimal.ZERO);
                    item.setSubjectiveAiComment("未返回评估结果");
                    item.setFinalScore(BigDecimal.ZERO);
                    weakPoints.addAll(supportService.readList(question.getKnowledgePoints()));
                    continue;
                }

                BigDecimal normalized = question.getQuestionScore()
                    .multiply(evaluation.getScore() == null ? BigDecimal.ZERO : evaluation.getScore())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                item.setSubjectiveAiScore(normalized);
                item.setSubjectiveAiComment(evaluation.getComment());
                item.setFinalScore(normalized);
                subjectiveTotal = subjectiveTotal.add(normalized);

                if (evaluation.getScore() == null || evaluation.getScore().compareTo(new BigDecimal("60")) < 0) {
                    weakPoints.addAll(evaluation.getWeakPoints() == null ? List.of() : evaluation.getWeakPoints());
                    weakPoints.addAll(supportService.readList(question.getKnowledgePoints()));
                }
            }

            aiComment = aiResult.getOverallComment();
            aiRecommendation = aiResult.getRecommendation();
            aiRequestPayload = aiResult.getRequestPayload();
            aiResponsePayload = aiResult.getResponsePayload();
        }

        answerItemRepository.saveAll(items);

        BigDecimal finalTotal = objectiveTotal.add(subjectiveTotal).setScale(2, RoundingMode.HALF_UP);
        boolean passSuggestion = finalTotal.compareTo(paper.getPassScore()) >= 0;

        ExamScoreResultEntity scoreResult = scoreResultRepository.findByTenantIdAndAnswerSheetIdAndDeletedFalse(tenantId, sheetId)
            .orElseGet(ExamScoreResultEntity::new);
        scoreResult.setAnswerSheetId(sheetId);
        scoreResult.setObjectiveTotalScore(objectiveTotal.setScale(2, RoundingMode.HALF_UP));
        scoreResult.setSubjectiveAiTotalScore(subjectiveTotal.setScale(2, RoundingMode.HALF_UP));
        scoreResult.setFinalTotalScore(finalTotal);
        scoreResult.setPassSuggestion(passSuggestion);
        scoreResult.setWeakKnowledgePoints(supportService.writeValue(weakPoints.stream().sorted().toList()));
        scoreResult.setAiComment(isBlank(aiComment) ? "自动判卷完成" : aiComment);
        scoreResult.setAiRecommendation(isBlank(aiRecommendation) ? (passSuggestion ? "PASS" : "FAIL") : aiRecommendation);
        scoreResult.setAiRequestPayload(aiRequestPayload);
        scoreResult.setAiResponsePayload(aiResponsePayload);
        scoreResult.setEvaluatedAt(LocalDateTime.now());
        scoreResultRepository.save(scoreResult);

        sheet.setSheetStatus(ExamAnswerSheetStatusEnum.GRADED);
        sheet.setSubmittedAt(LocalDateTime.now());
        sheet.setGradedAt(LocalDateTime.now());
        answerSheetRepository.save(sheet);

        operationLogService.record("SUBMIT_GRADE", BIZ_TYPE, String.valueOf(sheetId), "SUCCESS", "Submit and grade answer sheet");
        return getScoreResult(sheetId);
    }

    @Override
    @Transactional(readOnly = true)
    public ExamScoreResultVO getScoreResult(Long sheetId) {
        Long tenantId = supportService.requiredTenantId();
        ExamAnswerSheetEntity sheet = supportService.getAnswerSheetOrThrow(tenantId, sheetId);
        ExamScoreResultEntity result = scoreResultRepository.findByTenantIdAndAnswerSheetIdAndDeletedFalse(tenantId, sheetId)
            .orElseThrow(() -> new BusinessException(ExamErrorCode.SCORE_RESULT_NOT_FOUND));

        List<ExamAnswerItemEntity> answers = answerItemRepository.findByTenantIdAndAnswerSheetIdAndDeletedFalse(tenantId, sheetId);
        List<ExamQuestionEntity> questions = questionRepository.findByTenantIdAndPaperIdAndDeletedFalseOrderByQuestionNoAsc(tenantId, sheet.getPaperId());
        return toScoreResultVO(tenantId, result, answers, questions);
    }

    @Override
    @Transactional
    public ExamScoreResultVO reviewScore(Long sheetId, ExamScoreReviewRequest request) {
        Long tenantId = supportService.requiredTenantId();
        ExamAnswerSheetEntity sheet = supportService.getAnswerSheetOrThrow(tenantId, sheetId);
        if (sheet.getSheetStatus() != ExamAnswerSheetStatusEnum.GRADED && sheet.getSheetStatus() != ExamAnswerSheetStatusEnum.REVIEWED) {
            throw new BusinessException(ExamErrorCode.INVALID_SHEET_STATUS.code(), "Only GRADED/REVIEWED sheet can be reviewed");
        }

        ExamScoreResultEntity result = scoreResultRepository.findByTenantIdAndAnswerSheetIdAndDeletedFalse(tenantId, sheetId)
            .orElseThrow(() -> new BusinessException(ExamErrorCode.SCORE_RESULT_NOT_FOUND));

        List<ExamAnswerItemEntity> items = answerItemRepository.findByTenantIdAndAnswerSheetIdAndDeletedFalse(tenantId, sheetId);
        Map<Long, ExamAnswerItemEntity> itemMap = items.stream().collect(Collectors.toMap(ExamAnswerItemEntity::getQuestionId, item -> item, (a, b) -> a));

        if (request.getItemReviews() != null) {
            for (ExamReviewItemRequest itemRequest : request.getItemReviews()) {
                ExamAnswerItemEntity item = itemMap.get(itemRequest.getQuestionId());
                if (item == null) {
                    throw new BusinessException(ExamErrorCode.INVALID_REQUEST.code(), "Question not found in answer sheet");
                }
                item.setManualScore(itemRequest.getManualScore());
                item.setManualComment(itemRequest.getManualComment());
                item.setReviewed(Boolean.TRUE);
            }
            answerItemRepository.saveAll(items);
        }

        BigDecimal finalTotal = items.stream()
            .map(item -> item.getManualScore() != null ? item.getManualScore() : (item.getFinalScore() == null ? BigDecimal.ZERO : item.getFinalScore()))
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);

        ExamPaperEntity paper = supportService.getPaperOrThrow(tenantId, sheet.getPaperId());
        boolean passSuggestion = request.getForcePassSuggestion() != null
            ? request.getForcePassSuggestion()
            : finalTotal.compareTo(paper.getPassScore()) >= 0;

        result.setFinalTotalScore(finalTotal);
        result.setPassSuggestion(passSuggestion);
        result.setReviewComment(request.getReviewComment());
        result.setReviewedBy(currentOperator());
        result.setReviewedAt(LocalDateTime.now());
        scoreResultRepository.save(result);

        sheet.setSheetStatus(ExamAnswerSheetStatusEnum.REVIEWED);
        answerSheetRepository.save(sheet);

        operationLogService.record("REVIEW_SCORE", BIZ_TYPE, String.valueOf(sheetId), "SUCCESS", "Manual review exam score");
        return getScoreResult(sheetId);
    }

    private Map<String, Object> buildPaperConfig(ExamPaperGenerateRequest request) {
        Map<String, Object> config = new HashMap<>();
        config.put("singleChoiceCount", request.getSingleChoiceCount());
        config.put("multipleChoiceCount", request.getMultipleChoiceCount());
        config.put("trueFalseCount", request.getTrueFalseCount());
        config.put("shortAnswerCount", request.getShortAnswerCount());
        config.put("scenarioAnalysisCount", request.getScenarioAnalysisCount());
        config.put("singleChoiceScore", request.getSingleChoiceScore());
        config.put("multipleChoiceScore", request.getMultipleChoiceScore());
        config.put("trueFalseScore", request.getTrueFalseScore());
        config.put("shortAnswerScore", request.getShortAnswerScore());
        config.put("scenarioAnalysisScore", request.getScenarioAnalysisScore());
        int total = request.getSingleChoiceCount() + request.getMultipleChoiceCount() + request.getTrueFalseCount()
            + request.getShortAnswerCount() + request.getScenarioAnalysisCount();
        config.put("totalQuestionCount", total);
        return config;
    }

    private void refreshPaperStats(Long tenantId, Long paperId, BigDecimal passScoreOverride) {
        ExamPaperEntity paper = supportService.getPaperOrThrow(tenantId, paperId);
        List<ExamQuestionEntity> questions = questionRepository.findByTenantIdAndPaperIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(tenantId, paperId, Boolean.TRUE);

        BigDecimal objective = BigDecimal.ZERO;
        BigDecimal subjective = BigDecimal.ZERO;
        for (ExamQuestionEntity question : questions) {
            if (isObjectiveQuestion(question.getQuestionType())) {
                objective = objective.add(question.getQuestionScore());
            } else {
                subjective = subjective.add(question.getQuestionScore());
            }
        }
        BigDecimal total = objective.add(subjective).setScale(2, RoundingMode.HALF_UP);

        paper.setQuestionCount(questions.size());
        paper.setObjectiveTotalScore(objective.setScale(2, RoundingMode.HALF_UP));
        paper.setSubjectiveTotalScore(subjective.setScale(2, RoundingMode.HALF_UP));
        paper.setTotalScore(total);
        if (passScoreOverride != null) {
            paper.setPassScore(passScoreOverride);
        } else if (paper.getPassScore() == null || paper.getPassScore().compareTo(BigDecimal.ZERO) <= 0) {
            paper.setPassScore(total.multiply(new BigDecimal("0.6")).setScale(2, RoundingMode.HALF_UP));
        }
        paperRepository.save(paper);
    }

    private BigDecimal resolveQuestionScore(ExamQuestionTypeEnum type, ExamPaperGenerateRequest request) {
        return switch (type) {
            case SINGLE_CHOICE -> request.getSingleChoiceScore();
            case MULTIPLE_CHOICE -> request.getMultipleChoiceScore();
            case TRUE_FALSE -> request.getTrueFalseScore();
            case SHORT_ANSWER -> request.getShortAnswerScore();
            case SCENARIO_ANALYSIS -> request.getScenarioAnalysisScore();
        };
    }

    private ExamQuestionTypeEnum parseQuestionType(String questionType) {
        if (questionType == null || questionType.isBlank()) {
            return ExamQuestionTypeEnum.SINGLE_CHOICE;
        }
        try {
            return ExamQuestionTypeEnum.valueOf(questionType.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return ExamQuestionTypeEnum.SINGLE_CHOICE;
        }
    }

    private boolean isObjectiveQuestion(ExamQuestionTypeEnum type) {
        return type == ExamQuestionTypeEnum.SINGLE_CHOICE || type == ExamQuestionTypeEnum.MULTIPLE_CHOICE || type == ExamQuestionTypeEnum.TRUE_FALSE;
    }

    private boolean objectiveAnswerCorrect(ExamQuestionEntity question, String answerContent) {
        List<String> standard = supportService.readList(question.getCorrectAnswer()).stream()
            .map(item -> item.trim().toUpperCase(Locale.ROOT)).filter(item -> !item.isBlank()).toList();
        List<String> submitted = normalizeSubmittedAnswers(answerContent);

        if (question.getQuestionType() == ExamQuestionTypeEnum.MULTIPLE_CHOICE) {
            return new HashSet<>(standard).equals(new HashSet<>(submitted));
        }
        if (standard.isEmpty() || submitted.isEmpty()) {
            return false;
        }
        return standard.get(0).equalsIgnoreCase(submitted.get(0));
    }

    private List<String> normalizeSubmittedAnswers(String answerContent) {
        if (answerContent == null || answerContent.isBlank()) {
            return List.of();
        }
        String trimmed = answerContent.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            try {
                return supportService.readValue(trimmed, String[].class) == null
                    ? List.of()
                    : List.of(supportService.readValue(trimmed, String[].class)).stream()
                    .map(item -> item == null ? "" : item.trim().toUpperCase(Locale.ROOT))
                    .filter(item -> !item.isBlank()).toList();
            } catch (Exception ignore) {
            }
        }
        return List.of(trimmed.split("[,，;；\\s]+"))
            .stream().map(item -> item.trim().toUpperCase(Locale.ROOT)).filter(item -> !item.isBlank()).toList();
    }

    private Map<Long, String> loadCandidateNameMap(Long tenantId, Collection<Long> candidateIds) {
        if (candidateIds == null || candidateIds.isEmpty()) {
            return Map.of();
        }
        return candidateRepository.findByTenantIdAndIdInAndDeletedFalse(tenantId, candidateIds)
            .stream().collect(Collectors.toMap(CandidateEntity::getId, CandidateEntity::getCandidateName));
    }

    private String resolvePaperName(String paperName, String jobName) {
        if (!isBlank(paperName)) {
            return paperName;
        }
        return (jobName == null ? "Exam" : jobName) + "_" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now());
    }

    private String buildJobJson(JobEntity job, JobRequirementEntity requirement) {
        Map<String, Object> map = new HashMap<>();
        map.put("jobId", job.getId());
        map.put("jobName", job.getJobName());
        map.put("jobCode", job.getJobCode());
        map.put("department", job.getDepartment());
        map.put("employmentType", job.getEmploymentType() == null ? null : job.getEmploymentType().name());
        map.put("workLocation", job.getWorkLocation());
        if (requirement != null) {
            map.put("educationRequirement", requirement.getEducationRequirement() == null ? null : requirement.getEducationRequirement().name());
            map.put("majorRequirement", requirement.getMajorRequirement());
            map.put("experienceMinYears", requirement.getExperienceMinYears());
            map.put("experienceMaxYears", requirement.getExperienceMaxYears());
            map.put("skillRequirements", supportService.readList(requirement.getSkillRequirements()));
        }
        return supportService.writeValue(map);
    }

    private ExamPaperVO toPaperVO(ExamPaperEntity entity) {
        ExamPaperVO vo = new ExamPaperVO();
        vo.setId(entity.getId());
        vo.setPaperName(entity.getPaperName());
        vo.setJobId(entity.getJobId());
        vo.setTalentProfileVersionId(entity.getTalentProfileVersionId());
        vo.setPaperStatus(entity.getPaperStatus().name());
        vo.setQuestionCount(entity.getQuestionCount());
        vo.setObjectiveTotalScore(entity.getObjectiveTotalScore());
        vo.setSubjectiveTotalScore(entity.getSubjectiveTotalScore());
        vo.setTotalScore(entity.getTotalScore());
        vo.setPassScore(entity.getPassScore());
        vo.setRemark(entity.getRemark());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private ExamQuestionVO toQuestionVO(ExamQuestionEntity entity) {
        ExamQuestionVO vo = new ExamQuestionVO();
        vo.setId(entity.getId());
        vo.setPaperId(entity.getPaperId());
        vo.setQuestionNo(entity.getQuestionNo());
        vo.setQuestionType(entity.getQuestionType().name());
        vo.setQuestionStem(entity.getQuestionStem());
        vo.setOptions(supportService.readList(entity.getOptionJson()));
        vo.setCorrectAnswer(supportService.readList(entity.getCorrectAnswer()));
        vo.setReferenceAnswer(entity.getReferenceAnswer());
        vo.setKnowledgePoints(supportService.readList(entity.getKnowledgePoints()));
        vo.setQuestionScore(entity.getQuestionScore());
        vo.setSourceType(entity.getSourceType().name());
        vo.setActive(entity.getActive());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private ExamAnswerSheetVO toAnswerSheetVO(ExamAnswerSheetEntity entity, String candidateName) {
        ExamAnswerSheetVO vo = new ExamAnswerSheetVO();
        vo.setId(entity.getId());
        vo.setPaperId(entity.getPaperId());
        vo.setCandidateId(entity.getCandidateId());
        vo.setCandidateName(candidateName == null ? "" : candidateName);
        vo.setSheetStatus(entity.getSheetStatus().name());
        vo.setStartedAt(entity.getStartedAt());
        vo.setSubmittedAt(entity.getSubmittedAt());
        vo.setGradedAt(entity.getGradedAt());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    private ExamAnswerItemVO toAnswerItemVO(ExamAnswerItemEntity entity) {
        ExamAnswerItemVO vo = new ExamAnswerItemVO();
        vo.setId(entity.getId());
        vo.setAnswerSheetId(entity.getAnswerSheetId());
        vo.setQuestionId(entity.getQuestionId());
        vo.setQuestionType(entity.getQuestionType().name());
        vo.setQuestionStemSnapshot(entity.getQuestionStemSnapshot());
        vo.setAnswerContent(entity.getAnswerContent());
        vo.setIsCorrect(entity.getIsCorrect());
        vo.setObjectiveScore(entity.getObjectiveScore());
        vo.setSubjectiveAiScore(entity.getSubjectiveAiScore());
        vo.setSubjectiveAiComment(entity.getSubjectiveAiComment());
        vo.setFinalScore(entity.getFinalScore());
        vo.setManualScore(entity.getManualScore());
        vo.setManualComment(entity.getManualComment());
        vo.setReviewed(entity.getReviewed());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private ExamScoreResultVO toScoreResultVO(Long tenantId,
                                              ExamScoreResultEntity entity,
                                              List<ExamAnswerItemEntity> answers,
                                              List<ExamQuestionEntity> questions) {
        Map<Long, ExamQuestionEntity> questionMap = questions.stream().collect(Collectors.toMap(ExamQuestionEntity::getId, q -> q, (a, b) -> a));

        ExamScoreResultVO vo = new ExamScoreResultVO();
        vo.setId(entity.getId());
        vo.setAnswerSheetId(entity.getAnswerSheetId());
        vo.setObjectiveTotalScore(entity.getObjectiveTotalScore());
        vo.setSubjectiveAiTotalScore(entity.getSubjectiveAiTotalScore());
        vo.setFinalTotalScore(entity.getFinalTotalScore());
        vo.setPassSuggestion(entity.getPassSuggestion());
        vo.setWeakKnowledgePoints(supportService.readList(entity.getWeakKnowledgePoints()));
        vo.setAiComment(entity.getAiComment());
        vo.setAiRecommendation(entity.getAiRecommendation());
        vo.setReviewComment(entity.getReviewComment());
        vo.setReviewedBy(entity.getReviewedBy());
        vo.setReviewedAt(entity.getReviewedAt());
        vo.setEvaluatedAt(entity.getEvaluatedAt());

        List<ExamQuestionScoreVO> questionScores = answers.stream().map(answer -> {
            ExamQuestionEntity question = questionMap.get(answer.getQuestionId());
            ExamQuestionScoreVO scoreVO = new ExamQuestionScoreVO();
            scoreVO.setQuestionId(answer.getQuestionId());
            scoreVO.setQuestionType(answer.getQuestionType().name());
            scoreVO.setQuestionScore(question == null ? BigDecimal.ZERO : question.getQuestionScore());
            scoreVO.setObtainedScore(answer.getManualScore() == null
                ? (answer.getFinalScore() == null ? BigDecimal.ZERO : answer.getFinalScore())
                : answer.getManualScore());
            scoreVO.setComment(isBlank(answer.getManualComment()) ? answer.getSubjectiveAiComment() : answer.getManualComment());
            return scoreVO;
        }).toList();
        vo.setQuestionScores(questionScores);

        return vo;
    }

    private String currentOperator() {
        return Objects.requireNonNullElse(UserContextHolder.getUserId(), "system");
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
