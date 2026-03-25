package org.voting.domain.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.voting.api.model.request.AddElectionOptionRequest;
import org.voting.api.model.request.CreateElectionRequest;
import org.voting.api.model.request.UpdateElectionStatusRequest;
import org.voting.api.model.response.ElectionResponse;
import org.voting.domain.entity.ElectionEntity;
import org.voting.domain.entity.ElectionOptionEntity;
import org.voting.domain.entity.ElectionStatus;
import org.voting.domain.exception.BusinessException;
import org.voting.domain.repository.ElectionOptionRepository;
import org.voting.domain.repository.ElectionRepository;
import org.voting.domain.repository.VoteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ElectionServiceTest {

    @Mock
    private ElectionRepository electionRepository;

    @Mock
    private ElectionOptionRepository electionOptionRepository;

    @Mock
    private VoteRepository voteRepository;

    @InjectMocks
    private ElectionService electionService;

    @Test
    void create_shouldCreateDraftElection() {
        CreateElectionRequest request = new CreateElectionRequest();
        request.setName("Best Java Framework");

        ElectionEntity saved = new ElectionEntity();
        saved.setId(1L);
        saved.setName("Best Java Framework");
        saved.setStatus(ElectionStatus.DRAFT);
        saved.setCreatedAt(OffsetDateTime.now());

        when(electionRepository.save(any(ElectionEntity.class))).thenReturn(saved);

        ElectionResponse response = electionService.create(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Best Java Framework");
        assertThat(response.getStatus()).isEqualTo(ElectionStatus.DRAFT);
        assertThat(response.getOptions()).isEmpty();
        verify(electionRepository).save(any(ElectionEntity.class));
    }

    @Test
    void addOption_shouldAddOptionToDraftElection() {
        Long electionId = 10L;

        AddElectionOptionRequest request = new AddElectionOptionRequest();
        request.setName("Option A");

        ElectionEntity election = new ElectionEntity();
        election.setId(electionId);
        election.setStatus(ElectionStatus.DRAFT);

        when(electionOptionRepository.existsByElectionIdAndNameIgnoreCase(electionId, request.getName()))
                .thenReturn(false);
        when(electionRepository.findById(electionId)).thenReturn(Optional.of(election));
        when(electionOptionRepository.save(any(ElectionOptionEntity.class))).thenAnswer(invocation -> {
            ElectionOptionEntity option = invocation.getArgument(0);
            option.setId(100L);
            return option;
        });
        when(electionOptionRepository.findAllByElectionId(electionId)).thenReturn(List.of());

        ElectionResponse response = electionService.addOption(electionId, request);

        assertThat(response.getId()).isEqualTo(electionId);
        verify(electionOptionRepository).save(any(ElectionOptionEntity.class));
    }

    @Test
    void addOption_shouldRejectDuplicateOptionName() {
        Long electionId = 10L;

        AddElectionOptionRequest request = new AddElectionOptionRequest();
        request.setName("Option A");

        ElectionEntity election = new ElectionEntity();
        election.setId(electionId);
        election.setStatus(ElectionStatus.DRAFT);

        when(electionRepository.findById(electionId)).thenReturn(Optional.of(election));
        when(electionOptionRepository.existsByElectionIdAndNameIgnoreCase(electionId, request.getName()))
                .thenReturn(true);

        assertThatThrownBy(() -> electionService.addOption(electionId, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already exists");

        verify(electionOptionRepository, never()).save(any(ElectionOptionEntity.class));
    }

    @Test
    void updateStatus_shouldUpdateStatus() {
        Long electionId = 10L;

        UpdateElectionStatusRequest request = new UpdateElectionStatusRequest();
        request.setStatus(ElectionStatus.ACTIVE);

        ElectionEntity election = new ElectionEntity();
        election.setId(electionId);
        election.setStatus(ElectionStatus.DRAFT);

        when(electionRepository.findById(electionId)).thenReturn(Optional.of(election));
        when(electionRepository.save(any(ElectionEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(electionOptionRepository.findAllByElectionId(electionId)).thenReturn(List.of());

        ElectionResponse response = electionService.updateStatus(electionId, request);

        assertThat(response.getStatus()).isEqualTo(ElectionStatus.ACTIVE);
        verify(electionRepository).save(any(ElectionEntity.class));
    }

    @Test
    void getAll_shouldReturnElectionsWithOptions() {
        ElectionEntity election = new ElectionEntity();
        election.setId(1L);
        election.setName("Election 1");
        election.setStatus(ElectionStatus.DRAFT);
        election.setCreatedAt(OffsetDateTime.now());

        ElectionOptionEntity option = new ElectionOptionEntity();
        option.setId(11L);
        option.setName("Option A");
        option.setElection(election);

        when(electionRepository.findAll()).thenReturn(List.of(election));
        when(electionOptionRepository.findAllByElectionIdIn(List.of(1L))).thenReturn(List.of(option));

        List<ElectionResponse> result = electionService.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOptions()).hasSize(1);
        assertThat(result.get(0).getOptions().get(0).getName()).isEqualTo("Option A");
    }
}