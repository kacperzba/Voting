package org.voting.domain.repository;

import java.util.List;

import org.voting.domain.entity.VoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface VoteRepository extends JpaRepository<VoteEntity, Long> {

    boolean existsByVoterIdAndElectionId(Long voterId, Long electionId);

    @Query("""
            select v.option.id, count(v.id)
            from VoteEntity v
            where v.election.id = :electionId
            group by v.option.id
            """)
    List<Object[]> countVotesByElectionId(Long electionId);
}
