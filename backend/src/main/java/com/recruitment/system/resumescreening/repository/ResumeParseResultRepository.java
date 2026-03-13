package com.recruitment.system.resumescreening.repository;

import com.recruitment.system.resumescreening.entity.ResumeParseResultEntity;
import com.recruitment.system.resumescreening.enums.ResumeParseStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ResumeParseResultRepository extends JpaRepository<ResumeParseResultEntity, Long> {

    Optional<ResumeParseResultEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    Optional<ResumeParseResultEntity> findByTenantIdAndResumeAttachmentIdAndDeletedFalse(Long tenantId, Long resumeAttachmentId);

    List<ResumeParseResultEntity> findByTenantIdAndCandidateIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId, Long candidateId);

    List<ResumeParseResultEntity> findByTenantIdAndParseStatusAndDeletedFalse(Long tenantId, ResumeParseStatusEnum parseStatus);

    List<ResumeParseResultEntity> findByTenantIdAndResumeAttachmentIdInAndDeletedFalse(Long tenantId, Collection<Long> attachmentIds);

    List<ResumeParseResultEntity> findByTenantIdAndCandidateIdInAndParseStatusAndDeletedFalse(
        Long tenantId, Collection<Long> candidateIds, ResumeParseStatusEnum parseStatus);
}
