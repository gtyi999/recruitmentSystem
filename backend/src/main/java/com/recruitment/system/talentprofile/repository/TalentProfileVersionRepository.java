package com.recruitment.system.talentprofile.repository;

import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TalentProfileVersionRepository extends JpaRepository<TalentProfileVersionEntity, Long> {

    List<TalentProfileVersionEntity> findByTenantIdAndJobIdAndDeletedFalseOrderByVersionNoDesc(Long tenantId, Long jobId);

    Optional<TalentProfileVersionEntity> findByTenantIdAndIdAndDeletedFalse(Long tenantId, Long id);

    Optional<TalentProfileVersionEntity> findByTenantIdAndProfileIdAndVersionNoAndDeletedFalse(Long tenantId, Long profileId, Integer versionNo);
}
