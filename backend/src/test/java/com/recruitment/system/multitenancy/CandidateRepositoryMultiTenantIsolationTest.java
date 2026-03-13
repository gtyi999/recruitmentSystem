package com.recruitment.system.multitenancy;

import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.common.context.UserContextHolder;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.enums.CandidateStatusEnum;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;

@DataJpaTest
@TestPropertySource(properties = {
    "spring.flyway.enabled=false",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class CandidateRepositoryMultiTenantIsolationTest {

    @Autowired
    private CandidateRepository candidateRepository;

    @AfterEach
    void clearContext() {
        TenantContextHolder.clear();
        UserContextHolder.clear();
    }

    @Test
    void shouldIsolateCandidateByTenant() {
        TenantContextHolder.setTenantId(1001L);
        UserContextHolder.setUserId("u1001");
        CandidateEntity tenant1Candidate = buildCandidate("Alice-1001");
        candidateRepository.save(tenant1Candidate);

        TenantContextHolder.setTenantId(2002L);
        UserContextHolder.setUserId("u2002");
        CandidateEntity tenant2Candidate = buildCandidate("Bob-2002");
        candidateRepository.save(tenant2Candidate);

        Optional<CandidateEntity> hit = candidateRepository.findByIdAndTenantIdAndDeletedFalse(tenant1Candidate.getId(), 1001L);
        Optional<CandidateEntity> blocked = candidateRepository.findByIdAndTenantIdAndDeletedFalse(tenant1Candidate.getId(), 2002L);

        Assertions.assertTrue(hit.isPresent());
        Assertions.assertEquals("Alice-1001", hit.get().getCandidateName());
        Assertions.assertTrue(blocked.isEmpty());
    }

    private CandidateEntity buildCandidate(String name) {
        CandidateEntity entity = new CandidateEntity();
        entity.setCandidateName(name);
        entity.setCandidateStatus(CandidateStatusEnum.NEW);
        entity.setPhone("13800000000");
        entity.setEmail(name.toLowerCase() + "@example.com");
        return entity;
    }
}
