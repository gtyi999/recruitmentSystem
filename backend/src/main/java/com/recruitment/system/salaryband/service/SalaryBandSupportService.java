package com.recruitment.system.salaryband.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.job.entity.JobRequirementEntity;
import com.recruitment.system.job.repository.JobRepository;
import com.recruitment.system.job.repository.JobRequirementRepository;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.salaryband.entity.SalaryBandAnalysisEntity;
import com.recruitment.system.salaryband.entity.SalaryBandAiRecordEntity;
import com.recruitment.system.salaryband.entity.SalaryEducationExperienceFactorEntity;
import com.recruitment.system.salaryband.entity.SalaryIndustryReferenceEntity;
import com.recruitment.system.salaryband.entity.SalaryRegionCoefficientEntity;
import com.recruitment.system.salaryband.enums.SalaryBandAiRecordStatusEnum;
import com.recruitment.system.salaryband.enums.SalaryBandAnalysisStatusEnum;
import com.recruitment.system.salaryband.enums.SalaryBandErrorCode;
import com.recruitment.system.salaryband.repository.SalaryBandAiRecordRepository;
import com.recruitment.system.salaryband.repository.SalaryBandAnalysisRepository;
import com.recruitment.system.salaryband.repository.SalaryEducationExperienceFactorRepository;
import com.recruitment.system.salaryband.repository.SalaryIndustryReferenceRepository;
import com.recruitment.system.salaryband.repository.SalaryRegionCoefficientRepository;
import com.recruitment.system.salaryband.vo.SalaryBandAiSummaryVO;
import com.recruitment.system.salaryband.vo.SalaryBandAnalysisVO;
import com.recruitment.system.salaryband.vo.SalaryBandRuleCalcVO;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.talentprofile.repository.TalentProfileVersionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class SalaryBandSupportService {

    private final SalaryBandAnalysisRepository analysisRepository;
    private final SalaryBandAiRecordRepository aiRecordRepository;
    private final SalaryIndustryReferenceRepository industryReferenceRepository;
    private final SalaryRegionCoefficientRepository regionCoefficientRepository;
    private final SalaryEducationExperienceFactorRepository educationFactorRepository;
    private final JobRepository jobRepository;
    private final JobRequirementRepository jobRequirementRepository;
    private final CandidateRepository candidateRepository;
    private final TalentProfileVersionRepository talentProfileVersionRepository;
    private final ObjectMapper objectMapper;

    public SalaryBandSupportService(SalaryBandAnalysisRepository analysisRepository,
                                    SalaryBandAiRecordRepository aiRecordRepository,
                                    SalaryIndustryReferenceRepository industryReferenceRepository,
                                    SalaryRegionCoefficientRepository regionCoefficientRepository,
                                    SalaryEducationExperienceFactorRepository educationFactorRepository,
                                    JobRepository jobRepository,
                                    JobRequirementRepository jobRequirementRepository,
                                    CandidateRepository candidateRepository,
                                    TalentProfileVersionRepository talentProfileVersionRepository,
                                    ObjectMapper objectMapper) {
        this.analysisRepository = analysisRepository;
        this.aiRecordRepository = aiRecordRepository;
        this.industryReferenceRepository = industryReferenceRepository;
        this.regionCoefficientRepository = regionCoefficientRepository;
        this.educationFactorRepository = educationFactorRepository;
        this.jobRepository = jobRepository;
        this.jobRequirementRepository = jobRequirementRepository;
        this.candidateRepository = candidateRepository;
        this.talentProfileVersionRepository = talentProfileVersionRepository;
        this.objectMapper = objectMapper;
    }

    public Long requiredTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(SalaryBandErrorCode.TENANT_REQUIRED);
        }
        return tenantId;
    }

    public JobEntity getJobOrThrow(Long tenantId, Long jobId) {
        return jobRepository.findByIdAndTenantIdAndDeletedFalse(jobId, tenantId)
            .orElseThrow(() -> new BusinessException(SalaryBandErrorCode.JOB_NOT_FOUND));
    }

    public JobRequirementEntity getJobRequirementOrThrow(Long tenantId, Long jobId) {
        return jobRequirementRepository.findByJobIdAndTenantIdAndDeletedFalse(jobId, tenantId)
            .orElseThrow(() -> new BusinessException(SalaryBandErrorCode.JOB_NOT_FOUND.code(), "Job requirement not found"));
    }

    public CandidateEntity getCandidateOrThrow(Long tenantId, Long candidateId) {
        return candidateRepository.findByIdAndTenantIdAndDeletedFalse(candidateId, tenantId)
            .orElseThrow(() -> new BusinessException(SalaryBandErrorCode.CANDIDATE_NOT_FOUND));
    }

    public SalaryIndustryReferenceEntity getIndustryReferenceOrThrow(Long tenantId, String industryCode, Integer years) {
        return industryReferenceRepository
            .findFirstByTenantIdAndIndustryCodeAndExperienceMinYearsLessThanEqualAndExperienceMaxYearsGreaterThanEqualAndDeletedFalse(
                tenantId, industryCode, years, years)
            .orElseThrow(() -> new BusinessException(SalaryBandErrorCode.INDUSTRY_REFERENCE_NOT_FOUND));
    }

    public SalaryRegionCoefficientEntity getRegionCoefficientOrThrow(Long tenantId, String regionCode) {
        return regionCoefficientRepository.findByTenantIdAndRegionCodeAndDeletedFalse(tenantId, regionCode)
            .orElseThrow(() -> new BusinessException(SalaryBandErrorCode.REGION_COEFFICIENT_NOT_FOUND));
    }

    public SalaryEducationExperienceFactorEntity getEducationFactorOrThrow(Long tenantId, String educationLevel, Integer years) {
        return educationFactorRepository
            .findFirstByTenantIdAndEducationLevelAndExperienceMinYearsLessThanEqualAndExperienceMaxYearsGreaterThanEqualAndDeletedFalse(
                tenantId, educationLevel, years, years)
            .orElseThrow(() -> new BusinessException(SalaryBandErrorCode.EDUCATION_FACTOR_NOT_FOUND));
    }

    public TalentProfileVersionEntity getTalentProfileVersionOrNull(Long tenantId, Long versionId) {
        if (versionId == null) {
            return null;
        }
        return talentProfileVersionRepository.findByTenantIdAndIdAndDeletedFalse(tenantId, versionId).orElse(null);
    }

    public SalaryBandAnalysisEntity getAnalysisOrThrow(Long tenantId, Long analysisId) {
        return analysisRepository.findByIdAndTenantIdAndDeletedFalse(analysisId, tenantId)
            .orElseThrow(() -> new BusinessException(SalaryBandErrorCode.ANALYSIS_NOT_FOUND));
    }

    public String writeValue(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize json", e);
        }
    }

    public <T> T readValue(String json, Class<T> cls) {
        try {
            return objectMapper.readValue(json, cls);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to parse json", e);
        }
    }

    public List<String> readList(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }

    public SalaryBandAnalysisVO toVO(SalaryBandAnalysisEntity entity) {
        SalaryBandAnalysisVO vo = new SalaryBandAnalysisVO();
        vo.setId(entity.getId());
        vo.setJobId(entity.getJobId());
        vo.setCandidateId(entity.getCandidateId());
        vo.setTalentProfileVersionId(entity.getTalentProfileVersionId());
        vo.setAnalysisStatus(entity.getAnalysisStatus().name());
        vo.setRegionCode(entity.getRegionCode());
        vo.setIndustryCode(entity.getIndustryCode());
        vo.setEducationLevel(entity.getEducationLevel());
        vo.setYearsOfExperience(entity.getYearsOfExperience());
        vo.setRuleSalaryLow(entity.getRuleSalaryLow());
        vo.setRuleSalaryMedian(entity.getRuleSalaryMedian());
        vo.setRuleSalaryHigh(entity.getRuleSalaryHigh());
        vo.setAiSalaryLow(entity.getAiSalaryLow());
        vo.setAiSalaryMedian(entity.getAiSalaryMedian());
        vo.setAiSalaryHigh(entity.getAiSalaryHigh());
        vo.setFinalSalaryLow(entity.getFinalSalaryLow());
        vo.setFinalSalaryMedian(entity.getFinalSalaryMedian());
        vo.setFinalSalaryHigh(entity.getFinalSalaryHigh());
        vo.setAnalysisExplanation(entity.getAnalysisExplanation());
        vo.setFactorExplanation(entity.getFactorExplanation());
        vo.setRiskTips(readList(entity.getRiskTips()));
        vo.setOfferRangeSuggestion(entity.getOfferRangeSuggestion());
        vo.setHrAdjustRemark(entity.getHrAdjustRemark());
        vo.setConfirmedBy(entity.getConfirmedBy());
        vo.setConfirmedAt(entity.getConfirmedAt());
        vo.setRuleCalc(readValue(entity.getRuleCalcJson(), SalaryBandRuleCalcVO.class));
        vo.setAiSummary(entity.getAiSummaryJson() == null ? null : readValue(entity.getAiSummaryJson(), SalaryBandAiSummaryVO.class));
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    public SalaryBandAiRecordEntity buildFailedRecord(Long analysisId,
                                                      String model,
                                                      Double temperature,
                                                      Integer maxTokens,
                                                      String promptKey,
                                                      String promptVersion,
                                                      String systemPrompt,
                                                      String userPrompt,
                                                      String errorCode,
                                                      String errorMessage) {
        SalaryBandAiRecordEntity record = new SalaryBandAiRecordEntity();
        record.setAnalysisId(analysisId);
        record.setModel(model);
        record.setTemperature(BigDecimal.valueOf(temperature));
        record.setMaxTokens(maxTokens);
        record.setPromptTemplateKey(promptKey);
        record.setPromptTemplateVersion(promptVersion);
        record.setSystemPrompt(systemPrompt);
        record.setUserPrompt(userPrompt);
        record.setGenerationStatus(SalaryBandAiRecordStatusEnum.FAILED);
        record.setErrorCode(errorCode);
        record.setErrorMessage(errorMessage);
        record.setRetryCount(0);
        record.setStartedAt(java.time.LocalDateTime.now());
        record.setEndedAt(java.time.LocalDateTime.now());
        return record;
    }
}
