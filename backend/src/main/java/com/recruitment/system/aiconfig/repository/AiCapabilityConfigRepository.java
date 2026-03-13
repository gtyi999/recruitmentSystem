package com.recruitment.system.aiconfig.repository;

import com.recruitment.system.aiconfig.entity.AiCapabilityConfigEntity;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AiCapabilityConfigRepository extends JpaRepository<AiCapabilityConfigEntity, Long> {

    Optional<AiCapabilityConfigEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    Optional<AiCapabilityConfigEntity> findByTenantIdAndCapabilityCodeAndDeletedFalse(Long tenantId, AiCapabilityCodeEnum capabilityCode);

    List<AiCapabilityConfigEntity> findByTenantIdAndDeletedFalseOrderByUpdatedAtDesc(Long tenantId);
}

