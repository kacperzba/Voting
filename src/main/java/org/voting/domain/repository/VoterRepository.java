package org.voting.domain.repository;

import org.voting.domain.entity.VoterEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoterRepository extends JpaRepository<VoterEntity, Long> {
    boolean existsByEmail(String email);
}
