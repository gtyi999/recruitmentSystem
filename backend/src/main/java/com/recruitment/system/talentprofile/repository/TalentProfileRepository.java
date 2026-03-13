package com.recruitment.system.talentprofile.repository;

import com.recruitment.system.talentprofile.entity.TalentProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TalentProfileRepository extends JpaRepository<TalentProfileEntity, Long> {

    Optional<TalentProfileEntity> findByTenantIdAndJobIdAndDeletedFalse(Long tenantId, Long jobId);

    Optional<TalentProfileEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);
}
