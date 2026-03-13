package com.recruitment.system.aiconfig.repository;

import com.recruitment.system.aiconfig.entity.AiCapabilityConfigVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiCapabilityConfigVersionRepository extends JpaRepository<AiCapabilityConfigVersionEntity, Long> {

    List<AiCapabilityConfigVersionEntity> findByTenantIdAndCapabilityConfigIdAndDeletedFalseOrderByVersionNoDesc(Long tenantId, Long capabilityConfigId);

    List<AiCapabilityConfigVersionEntity> findByTenantIdAndCapabilityConfigIdAndVersionNoAndDeletedFalse(Long tenantId,
                                                                                                           Long capabilityConfigId,
                                                                                                           Integer versionNo);
}

