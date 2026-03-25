package org.voting.domain.service;

import java.time.OffsetDateTime;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.voting.api.model.request.CastVoteRequest;
import org.voting.api.model.response.VoteResponse;
import org.voting.domain.repository.VoteRepository;
import org.voting.domain.entity.ElectionEntity;
import org.voting.domain.entity.ElectionOptionEntity;
import org.voting.domain.entity.ElectionStatus;
import org.voting.domain.entity.VoteEntity;
import org.voting.domain.entity.VoterEntity;
import org.voting.domain.entity.VoterStatus;
import org.voting.domain.exception.BusinessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class VoteService {

    private final VoteRepository voteRepository;
    private final VoterService voterService;
    private final ElectionService electionService;

    @Transactional
    public VoteResponse castVote(CastVoteRequest request) {
        log.info("Casting vote: voterId={}, electionId={}, optionId={}",
                request.getVoterId(), request.getElectionId(), request.getOptionId());

        VoterEntity voter = voterService.getVoterEntity(request.getVoterId());
        if (voter.getStatus() == VoterStatus.BLOCKED) {
            log.warn("Blocked voter attempted to vote: voterId={}", voter.getId());
            throw new BusinessException("Blocked voter cannot vote");
        }

        ElectionEntity election = electionService.getElectionEntity(request.getElectionId());
        if (election.getStatus() != ElectionStatus.ACTIVE) {
            log.warn("Attempt to vote in non-active election: electionId={}, status={}",
                    election.getId(), election.getStatus());
            throw new BusinessException("Voting is allowed only for active elections");
        }

        ElectionOptionEntity option = electionService.getElectionOptionEntity(request.getOptionId());
        if (!option.getElection().getId().equals(election.getId())) {
            log.warn("Invalid option for election: optionId={}, electionId={}",
                    option.getId(), election.getId());
            throw new BusinessException("Option does not belong to given election");
        }

        if (voteRepository.existsByVoterIdAndElectionId(voter.getId(), election.getId())) {
            log.warn("Duplicate vote attempt: voterId={}, electionId={}",
                    voter.getId(), election.getId());
            throw new BusinessException("Voter has already voted in this election");
        }

        VoteEntity vote = new VoteEntity();
        vote.setVoter(voter);
        vote.setElection(election);
        vote.setOption(option);
        vote.setCreatedAt(OffsetDateTime.now());

        try {
            VoteEntity saved = voteRepository.save(vote);

            log.info("Vote successfully cast: voteId={}, voterId={}, electionId={}",
                    saved.getId(), voter.getId(), election.getId());

            return VoteResponse.builder()
                    .id(saved.getId())
                    .voterId(saved.getVoter().getId())
                    .electionId(saved.getElection().getId())
                    .optionId(saved.getOption().getId())
                    .createdAt(saved.getCreatedAt())
                    .build();

        } catch (DataIntegrityViolationException ex) {
            log.error("Duplicate vote detected at DB level: voterId={}, electionId={}",
                    voter.getId(), election.getId(), ex);
            throw new BusinessException("Voter has already voted in this election");
        }
    }
}
