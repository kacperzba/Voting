package org.voting.domain.repository;

import org.voting.domain.entity.ElectionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ElectionRepository extends JpaRepository<ElectionEntity, Long> {
}