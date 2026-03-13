package com.recruitment.system.resumescreening.repository;

import com.recruitment.system.resumescreening.entity.CandidateEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CandidateRepository extends JpaRepository<CandidateEntity, Long>, JpaSpecificationExecutor<CandidateEntity> {

    Optional<CandidateEntity> findByIdAndTenantIdAndDeletedFalse(Long id, Long tenantId);

    List<CandidateEntity> findByTenantIdAndIdInAndDeletedFalse(Long tenantId, Collection<Long> ids);
}
