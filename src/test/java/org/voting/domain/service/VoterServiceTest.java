package org.voting.domain.service;

import java.time.OffsetDateTime;
import java.util.Optional;

import org.voting.api.model.request.CreateVoterRequest;
import org.voting.api.model.request.UpdateVoterStatusRequest;
import org.voting.api.model.response.VoterResponse;
import org.voting.domain.entity.VoterEntity;
import org.voting.domain.entity.VoterStatus;
import org.voting.domain.exception.BusinessException;
import org.voting.domain.exception.NotFoundException;
import org.voting.domain.repository.VoterRepository;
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
class VoterServiceTest {

    @Mock
    private VoterRepository voterRepository;

    @InjectMocks
    private VoterService voterService;

    @Test
    void create_shouldCreateVoter() {
        CreateVoterRequest request = new CreateVoterRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("john@example.com");

        when(voterRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(voterRepository.save(any(VoterEntity.class))).thenAnswer(invocation -> {
            VoterEntity voter = invocation.getArgument(0);
            voter.setId(1L);
            return voter;
        });

        VoterResponse response = voterService.create(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("john@example.com");
        assertThat(response.getStatus()).isEqualTo(VoterStatus.ACTIVE);
        verify(voterRepository).save(any(VoterEntity.class));
    }

    @Test
    void create_shouldRejectDuplicateEmail() {
        CreateVoterRequest request = new CreateVoterRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("john@example.com");

        when(voterRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> voterService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already exists");

        verify(voterRepository, never()).save(any(VoterEntity.class));
    }

    @Test
    void updateStatus_shouldUpdateVoterStatus() {
        Long voterId = 1L;

        UpdateVoterStatusRequest request = new UpdateVoterStatusRequest();
        request.setStatus(VoterStatus.BLOCKED);

        VoterEntity voter = new VoterEntity();
        voter.setId(voterId);
        voter.setStatus(VoterStatus.ACTIVE);
        voter.setCreatedAt(OffsetDateTime.now());

        when(voterRepository.findById(voterId)).thenReturn(Optional.of(voter));
        when(voterRepository.save(any(VoterEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VoterResponse response = voterService.updateStatus(voterId, request);

        assertThat(response.getStatus()).isEqualTo(VoterStatus.BLOCKED);
        verify(voterRepository).save(any(VoterEntity.class));
    }

    @Test
    void getById_shouldThrowWhenVoterMissing() {
        when(voterRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> voterService.getById(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Voter not found");
    }
}