package org.voting.domain.service;

import org.voting.api.model.request.CastVoteRequest;
import org.voting.api.model.response.VoteResponse;
import org.voting.domain.entity.ElectionEntity;
import org.voting.domain.entity.ElectionOptionEntity;
import org.voting.domain.entity.ElectionStatus;
import org.voting.domain.entity.VoteEntity;
import org.voting.domain.entity.VoterEntity;
import org.voting.domain.entity.VoterStatus;
import org.voting.domain.exception.BusinessException;
import org.voting.domain.repository.VoteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VoteServiceTest {

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private VoterService voterService;

    @Mock
    private ElectionService electionService;

    @InjectMocks
    private VoteService voteService;

    @Test
    void castVote_shouldCastVoteSuccessfully() {
        CastVoteRequest request = new CastVoteRequest();
        request.setVoterId(1L);
        request.setElectionId(10L);
        request.setOptionId(100L);

        VoterEntity voter = new VoterEntity();
        voter.setId(1L);
        voter.setStatus(VoterStatus.ACTIVE);

        ElectionEntity election = new ElectionEntity();
        election.setId(10L);
        election.setStatus(ElectionStatus.ACTIVE);

        ElectionOptionEntity option = new ElectionOptionEntity();
        option.setId(100L);
        option.setElection(election);

        when(voterService.getVoterEntity(1L)).thenReturn(voter);
        when(electionService.getElectionEntity(10L)).thenReturn(election);
        when(electionService.getElectionOptionEntity(100L)).thenReturn(option);
        when(voteRepository.existsByVoterIdAndElectionId(1L, 10L)).thenReturn(false);
        when(voteRepository.save(any(VoteEntity.class))).thenAnswer(invocation -> {
            VoteEntity vote = invocation.getArgument(0);
            vote.setId(500L);
            return vote;
        });

        VoteResponse response = voteService.castVote(request);

        assertThat(response.getId()).isEqualTo(500L);
        assertThat(response.getVoterId()).isEqualTo(1L);
        assertThat(response.getElectionId()).isEqualTo(10L);
        assertThat(response.getOptionId()).isEqualTo(100L);
        verify(voteRepository).save(any(VoteEntity.class));
    }

    @Test
    void castVote_shouldRejectBlockedVoter() {
        CastVoteRequest request = new CastVoteRequest();
        request.setVoterId(1L);
        request.setElectionId(10L);
        request.setOptionId(100L);

        VoterEntity voter = new VoterEntity();
        voter.setId(1L);
        voter.setStatus(VoterStatus.BLOCKED);

        when(voterService.getVoterEntity(1L)).thenReturn(voter);

        assertThatThrownBy(() -> voteService.castVote(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Blocked voter cannot vote");

        verify(electionService, never()).getElectionEntity(any());
        verify(voteRepository, never()).save(any(VoteEntity.class));
    }

    @Test
    void castVote_shouldRejectNonActiveElection() {
        CastVoteRequest request = new CastVoteRequest();
        request.setVoterId(1L);
        request.setElectionId(10L);
        request.setOptionId(100L);

        VoterEntity voter = new VoterEntity();
        voter.setId(1L);
        voter.setStatus(VoterStatus.ACTIVE);

        ElectionEntity election = new ElectionEntity();
        election.setId(10L);
        election.setStatus(ElectionStatus.DRAFT);

        when(voterService.getVoterEntity(1L)).thenReturn(voter);
        when(electionService.getElectionEntity(10L)).thenReturn(election);

        assertThatThrownBy(() -> voteService.castVote(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("only for active elections");

        verify(voteRepository, never()).save(any(VoteEntity.class));
    }

    @Test
    void castVote_shouldRejectOptionFromAnotherElection() {
        CastVoteRequest request = new CastVoteRequest();
        request.setVoterId(1L);
        request.setElectionId(10L);
        request.setOptionId(100L);

        VoterEntity voter = new VoterEntity();
        voter.setId(1L);
        voter.setStatus(VoterStatus.ACTIVE);

        ElectionEntity election = new ElectionEntity();
        election.setId(10L);
        election.setStatus(ElectionStatus.ACTIVE);

        ElectionEntity otherElection = new ElectionEntity();
        otherElection.setId(99L);

        ElectionOptionEntity option = new ElectionOptionEntity();
        option.setId(100L);
        option.setElection(otherElection);

        when(voterService.getVoterEntity(1L)).thenReturn(voter);
        when(electionService.getElectionEntity(10L)).thenReturn(election);
        when(electionService.getElectionOptionEntity(100L)).thenReturn(option);

        assertThatThrownBy(() -> voteService.castVote(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("does not belong");

        verify(voteRepository, never()).save(any(VoteEntity.class));
    }

    @Test
    void castVote_shouldRejectDuplicateVote() {
        CastVoteRequest request = new CastVoteRequest();
        request.setVoterId(1L);
        request.setElectionId(10L);
        request.setOptionId(100L);

        VoterEntity voter = new VoterEntity();
        voter.setId(1L);
        voter.setStatus(VoterStatus.ACTIVE);

        ElectionEntity election = new ElectionEntity();
        election.setId(10L);
        election.setStatus(ElectionStatus.ACTIVE);

        ElectionOptionEntity option = new ElectionOptionEntity();
        option.setId(100L);
        option.setElection(election);

        when(voterService.getVoterEntity(1L)).thenReturn(voter);
        when(electionService.getElectionEntity(10L)).thenReturn(election);
        when(electionService.getElectionOptionEntity(100L)).thenReturn(option);
        when(voteRepository.existsByVoterIdAndElectionId(1L, 10L)).thenReturn(true);

        assertThatThrownBy(() -> voteService.castVote(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already voted");

        verify(voteRepository, never()).save(any(VoteEntity.class));
    }

    @Test
    void castVote_shouldTranslateDbDuplicateIntoBusinessException() {
        CastVoteRequest request = new CastVoteRequest();
        request.setVoterId(1L);
        request.setElectionId(10L);
        request.setOptionId(100L);

        VoterEntity voter = new VoterEntity();
        voter.setId(1L);
        voter.setStatus(VoterStatus.ACTIVE);

        ElectionEntity election = new ElectionEntity();
        election.setId(10L);
        election.setStatus(ElectionStatus.ACTIVE);

        ElectionOptionEntity option = new ElectionOptionEntity();
        option.setId(100L);
        option.setElection(election);

        when(voterService.getVoterEntity(1L)).thenReturn(voter);
        when(electionService.getElectionEntity(10L)).thenReturn(election);
        when(electionService.getElectionOptionEntity(100L)).thenReturn(option);
        when(voteRepository.existsByVoterIdAndElectionId(1L, 10L)).thenReturn(false);
        when(voteRepository.save(any(VoteEntity.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> voteService.castVote(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already voted");
    }
}