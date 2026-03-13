package com.recruitment.system.aiconfig.service;

import com.recruitment.system.aiconfig.dto.AiCallLogQueryRequest;
import com.recruitment.system.aiconfig.dto.AiCapabilityConfigSaveRequest;
import com.recruitment.system.aiconfig.entity.AiCapabilityConfigEntity;
import com.recruitment.system.aiconfig.entity.AiCapabilityConfigVersionEntity;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.enums.AiConfigChangeTypeEnum;
import com.recruitment.system.aiconfig.enums.AiConfigErrorCode;
import com.recruitment.system.aiconfig.repository.AiCapabilityConfigRepository;
import com.recruitment.system.aiconfig.repository.AiCapabilityConfigVersionRepository;
import com.recruitment.system.aiconfig.vo.AiCallLogVO;
import com.recruitment.system.aiconfig.vo.AiCapabilityConfigVO;
import com.recruitment.system.aiconfig.vo.AiCapabilityConfigVersionVO;
import com.recruitment.system.common.exception.BusinessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AiConfigCenterServiceImpl implements AiConfigCenterService {

    private final AiConfigSupportService supportService;
    private final AiCapabilityConfigRepository configRepository;
    private final AiCapabilityConfigVersionRepository versionRepository;
    private final JdbcTemplate jdbcTemplate;

    public AiConfigCenterServiceImpl(AiConfigSupportService supportService,
                                     AiCapabilityConfigRepository configRepository,
                                     AiCapabilityConfigVersionRepository versionRepository,
                                     JdbcTemplate jdbcTemplate) {
        this.supportService = supportService;
        this.configRepository = configRepository;
        this.versionRepository = versionRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public AiCapabilityConfigVO createConfig(AiCapabilityConfigSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        configRepository.findByTenantIdAndCapabilityCodeAndDeletedFalse(tenantId, request.getCapabilityCode())
            .ifPresent(item -> {
                throw new BusinessException(AiConfigErrorCode.INVALID_REQUEST.code(), "Capability config already exists");
            });

        AiCapabilityConfigEntity entity = new AiCapabilityConfigEntity();
        apply(entity, request);
        entity.setVersionNo(1);
        AiCapabilityConfigEntity saved = configRepository.save(entity);
        saveVersion(saved, AiConfigChangeTypeEnum.CREATE);
        return toVO(saved);
    }

    @Override
    @Transactional
    public AiCapabilityConfigVO updateConfig(Long configId, AiCapabilityConfigSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        AiCapabilityConfigEntity entity = getConfigOrThrow(tenantId, configId);

        apply(entity, request);
        entity.setVersionNo(entity.getVersionNo() + 1);
        AiCapabilityConfigEntity saved = configRepository.save(entity);
        saveVersion(saved, AiConfigChangeTypeEnum.UPDATE);
        return toVO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiCapabilityConfigVO> listConfigs() {
        Long tenantId = supportService.requiredTenantId();
        return configRepository.findByTenantIdAndDeletedFalseOrderByUpdatedAtDesc(tenantId)
            .stream().map(this::toVO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AiCapabilityConfigVO getConfig(Long configId) {
        Long tenantId = supportService.requiredTenantId();
        return toVO(getConfigOrThrow(tenantId, configId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiCapabilityConfigVersionVO> listVersions(Long configId) {
        Long tenantId = supportService.requiredTenantId();
        getConfigOrThrow(tenantId, configId);
        return versionRepository.findByTenantIdAndCapabilityConfigIdAndDeletedFalseOrderByVersionNoDesc(tenantId, configId)
            .stream().map(this::toVersionVO).toList();
    }

    @Override
    @Transactional
    public AiCapabilityConfigVO rollback(Long configId, Integer versionNo) {
        Long tenantId = supportService.requiredTenantId();
        AiCapabilityConfigEntity current = getConfigOrThrow(tenantId, configId);

        AiCapabilityConfigVersionEntity target = versionRepository
            .findByTenantIdAndCapabilityConfigIdAndVersionNoAndDeletedFalse(tenantId, configId, versionNo)
            .stream().findFirst()
            .orElseThrow(() -> new BusinessException(AiConfigErrorCode.VERSION_NOT_FOUND));

        current.setCapabilityCode(target.getCapabilityCode());
        current.setCapabilityName(target.getCapabilityName());
        current.setModelName(target.getModelName());
        current.setTemperature(target.getTemperature());
        current.setMaxTokens(target.getMaxTokens());
        current.setMaxRetries(target.getMaxRetries());
        current.setSystemPrompt(target.getSystemPrompt());
        current.setUserPromptTemplate(target.getUserPromptTemplate());
        current.setOutputSchema(target.getOutputSchema());
        current.setEnabled(target.getEnabled());
        current.setRemark(target.getRemark());
        current.setVersionNo(current.getVersionNo() + 1);

        AiCapabilityConfigEntity saved = configRepository.save(current);
        saveVersion(saved, AiConfigChangeTypeEnum.ROLLBACK);
        return toVO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiCallLogVO> queryLogs(AiCallLogQueryRequest request) {
        Long tenantId = supportService.requiredTenantId();
        int limit = request.getLimit() == null ? 100 : Math.min(Math.max(request.getLimit(), 1), 500);

        List<AiCallLogVO> logs = new ArrayList<>();
        logs.addAll(fetchLogs(tenantId, "talent_profile_generation", AiCapabilityCodeEnum.TALENT_PROFILE,
            "ai_talent_profile_generation_record", "model", "generation_status", "retry_count", "error_code", "error_message",
            "started_at", "ended_at", "created_at", "id"));
        logs.addAll(fetchLogs(tenantId, "resume_screening", AiCapabilityCodeEnum.RESUME_SCREENING,
            "ai_resume_screening_result", "ai_model", "result_status", "ai_retry_count", "error_code", "error_message",
            "created_at", "completed_at", "created_at", "id"));
        logs.addAll(fetchLogs(tenantId, "salary_band", AiCapabilityCodeEnum.SALARY_BAND,
            "ai_salary_band_ai_record", "model", "generation_status", "retry_count", "error_code", "error_message",
            "started_at", "ended_at", "created_at", "id"));
        logs.addAll(fetchLogs(tenantId, "interview_evaluation", AiCapabilityCodeEnum.INTERVIEW_EVALUATION,
            "ai_interview_evaluation", "model", "evaluation_scope", null, null, null,
            "evaluated_at", "evaluated_at", "created_at", "id"));
        logs.addAll(fetchLogs(tenantId, "exam_score", AiCapabilityCodeEnum.EXAM_SUBJECTIVE_EVALUATION,
            "ai_exam_score_result", "NULL", "ai_recommendation", null, null, null,
            "evaluated_at", "evaluated_at", "created_at", "id"));
        logs.addAll(fetchLogs(tenantId, "attendance_analysis", AiCapabilityCodeEnum.ATTENDANCE_ANALYSIS,
            "ai_attendance_analysis", "model", "analysis_status", null, "error_code", "error_message",
            "analyzed_at", "analyzed_at", "created_at", "id"));
        logs.addAll(fetchLogs(tenantId, "performance_analysis", AiCapabilityCodeEnum.PERFORMANCE_ANALYSIS,
            "ai_performance_ai_record", "model", "generation_status", "retry_count", "error_code", "error_message",
            "started_at", "ended_at", "created_at", "id"));

        if (request.getCapabilityCode() != null) {
            logs = logs.stream().filter(item -> item.getCapabilityCode() == request.getCapabilityCode()).toList();
        }
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            String targetStatus = request.getStatus().trim().toUpperCase(Locale.ROOT);
            logs = logs.stream().filter(item -> item.getStatus() != null
                && item.getStatus().toUpperCase(Locale.ROOT).contains(targetStatus)).toList();
        }
        if (request.getDateFrom() != null) {
            LocalDateTime dateFrom = request.getDateFrom();
            logs = logs.stream().filter(item -> item.getCreatedAt() != null && !item.getCreatedAt().isBefore(dateFrom)).toList();
        }
        if (request.getDateTo() != null) {
            LocalDateTime dateTo = request.getDateTo();
            logs = logs.stream().filter(item -> item.getCreatedAt() != null && !item.getCreatedAt().isAfter(dateTo)).toList();
        }

        return logs.stream()
            .sorted(Comparator.comparing(AiCallLogVO::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
            .limit(limit)
            .toList();
    }

    private List<AiCallLogVO> fetchLogs(Long tenantId,
                                        String source,
                                        AiCapabilityCodeEnum capabilityCode,
                                        String table,
                                        String modelColumn,
                                        String statusColumn,
                                        String retryColumn,
                                        String errorCodeColumn,
                                        String errorMessageColumn,
                                        String startedAtColumn,
                                        String endedAtColumn,
                                        String createdAtColumn,
                                        String idColumn) {
        String sql = "SELECT " + idColumn + " AS biz_id, " + modelColumn + " AS model_name, "
            + statusColumn + " AS status_text, "
            + (retryColumn == null ? "NULL" : retryColumn) + " AS retry_count, "
            + (errorCodeColumn == null ? "NULL" : errorCodeColumn) + " AS error_code, "
            + (errorMessageColumn == null ? "NULL" : errorMessageColumn) + " AS error_message, "
            + startedAtColumn + " AS started_at, " + endedAtColumn + " AS ended_at, "
            + createdAtColumn + " AS created_at FROM " + table + " WHERE tenant_id = ? AND deleted = 0 LIMIT 200";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            AiCallLogVO vo = new AiCallLogVO();
            vo.setSource(source);
            vo.setBizId(rs.getLong("biz_id"));
            vo.setCapabilityCode(capabilityCode);
            vo.setModel(rs.getString("model_name"));
            vo.setStatus(rs.getString("status_text"));
            int retryCount = rs.getInt("retry_count");
            vo.setRetryCount(rs.wasNull() ? null : retryCount);
            vo.setErrorCode(rs.getString("error_code"));
            vo.setErrorMessage(rs.getString("error_message"));
            Timestamp startedAt = rs.getTimestamp("started_at");
            Timestamp endedAt = rs.getTimestamp("ended_at");
            Timestamp createdAt = rs.getTimestamp("created_at");
            vo.setStartedAt(startedAt == null ? null : startedAt.toLocalDateTime());
            vo.setEndedAt(endedAt == null ? null : endedAt.toLocalDateTime());
            vo.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
            return vo;
        }, tenantId);
    }

    private AiCapabilityConfigEntity getConfigOrThrow(Long tenantId, Long configId) {
        return configRepository.findByIdAndTenantIdAndDeletedFalse(configId, tenantId)
            .orElseThrow(() -> new BusinessException(AiConfigErrorCode.CONFIG_NOT_FOUND));
    }

    private void apply(AiCapabilityConfigEntity entity, AiCapabilityConfigSaveRequest request) {
        entity.setCapabilityCode(request.getCapabilityCode());
        entity.setCapabilityName(request.getCapabilityName());
        entity.setModelName(request.getModelName());
        entity.setTemperature(request.getTemperature());
        entity.setMaxTokens(request.getMaxTokens());
        entity.setMaxRetries(request.getMaxRetries());
        entity.setSystemPrompt(request.getSystemPrompt());
        entity.setUserPromptTemplate(request.getUserPromptTemplate());
        entity.setOutputSchema(supportService.writeValue(request.getOutputSchema() == null ? Map.of() : request.getOutputSchema()));
        entity.setEnabled(request.getEnabled());
        entity.setRemark(request.getRemark());
    }

    private void saveVersion(AiCapabilityConfigEntity entity, AiConfigChangeTypeEnum changeType) {
        AiCapabilityConfigVersionEntity version = new AiCapabilityConfigVersionEntity();
        version.setCapabilityConfigId(entity.getId());
        version.setCapabilityCode(entity.getCapabilityCode());
        version.setCapabilityName(entity.getCapabilityName());
        version.setModelName(entity.getModelName());
        version.setTemperature(entity.getTemperature());
        version.setMaxTokens(entity.getMaxTokens());
        version.setMaxRetries(entity.getMaxRetries());
        version.setSystemPrompt(entity.getSystemPrompt());
        version.setUserPromptTemplate(entity.getUserPromptTemplate());
        version.setOutputSchema(entity.getOutputSchema());
        version.setEnabled(entity.getEnabled());
        version.setVersionNo(entity.getVersionNo());
        version.setChangeType(changeType);
        version.setRemark(entity.getRemark());
        versionRepository.save(version);
    }

    private AiCapabilityConfigVO toVO(AiCapabilityConfigEntity entity) {
        AiCapabilityConfigVO vo = new AiCapabilityConfigVO();
        vo.setId(entity.getId());
        vo.setCapabilityCode(entity.getCapabilityCode());
        vo.setCapabilityName(entity.getCapabilityName());
        vo.setModelName(entity.getModelName());
        vo.setTemperature(entity.getTemperature());
        vo.setMaxTokens(entity.getMaxTokens());
        vo.setMaxRetries(entity.getMaxRetries());
        vo.setSystemPrompt(entity.getSystemPrompt());
        vo.setUserPromptTemplate(entity.getUserPromptTemplate());
        vo.setOutputSchema(supportService.readMap(entity.getOutputSchema()));
        vo.setEnabled(entity.getEnabled());
        vo.setVersionNo(entity.getVersionNo());
        vo.setRemark(entity.getRemark());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private AiCapabilityConfigVersionVO toVersionVO(AiCapabilityConfigVersionEntity entity) {
        AiCapabilityConfigVersionVO vo = new AiCapabilityConfigVersionVO();
        vo.setId(entity.getId());
        vo.setCapabilityConfigId(entity.getCapabilityConfigId());
        vo.setCapabilityCode(entity.getCapabilityCode());
        vo.setCapabilityName(entity.getCapabilityName());
        vo.setModelName(entity.getModelName());
        vo.setTemperature(entity.getTemperature());
        vo.setMaxTokens(entity.getMaxTokens());
        vo.setMaxRetries(entity.getMaxRetries());
        vo.setSystemPrompt(entity.getSystemPrompt());
        vo.setUserPromptTemplate(entity.getUserPromptTemplate());
        vo.setOutputSchema(supportService.readMap(entity.getOutputSchema()));
        vo.setEnabled(entity.getEnabled());
        vo.setVersionNo(entity.getVersionNo());
        vo.setChangeType(entity.getChangeType().name());
        vo.setRemark(entity.getRemark());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }
}

