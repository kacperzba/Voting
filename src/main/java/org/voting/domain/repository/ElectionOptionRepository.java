package org.voting.domain.repository;

import java.util.List;

import org.voting.domain.entity.ElectionOptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ElectionOptionRepository extends JpaRepository<ElectionOptionEntity, Long> {
    boolean existsByElectionIdAndNameIgnoreCase(Long electionId, String name);

    List<ElectionOptionEntity> findAllByElectionId(Long electionId);

    List<ElectionOptionEntity> findAllByElectionIdIn(List<Long> electionIds);
}
