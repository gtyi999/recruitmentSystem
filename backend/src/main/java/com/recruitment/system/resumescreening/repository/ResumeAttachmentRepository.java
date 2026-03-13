package com.recruitment.system.resumescreening.repository;

import com.recruitment.system.resumescreening.entity.ResumeAttachmentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResumeAttachmentRepository extends JpaRepository<ResumeAttachmentEntity, Long> {

    Optional<ResumeAttachmentEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<ResumeAttachmentEntity> findByTenantIdAndCandidateIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId, Long candidateId);

    List<ResumeAttachmentEntity> findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(Long tenantId);

    Page<ResumeAttachmentEntity> findByTenantIdAndDeletedFalse(Long tenantId, Pageable pageable);

    Page<ResumeAttachmentEntity> findByTenantIdAndCandidateIdAndDeletedFalse(Long tenantId, Long candidateId, Pageable pageable);
}
