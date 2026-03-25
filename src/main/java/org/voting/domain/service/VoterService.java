package org.voting.domain.service;

import java.time.OffsetDateTime;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.voting.api.model.request.CreateVoterRequest;
import org.voting.api.model.request.UpdateVoterStatusRequest;
import org.voting.api.model.response.VoterResponse;
import org.voting.domain.repository.VoterRepository;
import org.voting.domain.entity.VoterEntity;
import org.voting.domain.entity.VoterStatus;
import org.voting.domain.exception.BusinessException;
import org.voting.domain.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class VoterService {

    private final VoterRepository voterRepository;

    @Transactional
    public VoterResponse create(CreateVoterRequest request) {

        log.info("Creating voter with email={}", request.getEmail());

        if (voterRepository.existsByEmail(request.getEmail())) {
            log.warn("Attempt to create duplicate voter email={}", request.getEmail());
            throw new BusinessException("Voter with given email already exists");
        }

        VoterEntity voter = new VoterEntity();
        voter.setFirstName(request.getFirstName());
        voter.setLastName(request.getLastName());
        voter.setEmail(request.getEmail());
        voter.setStatus(VoterStatus.ACTIVE);
        voter.setCreatedAt(OffsetDateTime.now());

        VoterEntity saved = voterRepository.save(voter);

        log.info("Voter created successfully: voterId={}, email={}", saved.getId(), saved.getEmail());

        return map(saved);
    }

    @Transactional
    public VoterResponse updateStatus(Long voterId, UpdateVoterStatusRequest request) {

        log.info("Updating voter status: voterId={}, newStatus={}", voterId, request.getStatus());

        VoterEntity voter = getVoterEntity(voterId);
        voter.setStatus(request.getStatus());

        VoterEntity saved = voterRepository.save(voter);

        log.info("Voter status updated: voterId={}, status={}", saved.getId(), saved.getStatus());

        return map(saved);
    }

    public VoterResponse getById(Long voterId) {

        log.debug("Fetching voter by id={}", voterId);

        return map(getVoterEntity(voterId));
    }

    public VoterEntity getVoterEntity(Long voterId) {
        return voterRepository.findById(voterId)
                .orElseThrow(() -> {
                    log.warn("Voter not found: voterId={}", voterId);
                    return new NotFoundException("Voter not found: " + voterId);
                });
    }

    private VoterResponse map(VoterEntity voter) {
        return VoterResponse.builder()
                .id(voter.getId())
                .firstName(voter.getFirstName())
                .lastName(voter.getLastName())
                .email(voter.getEmail())
                .status(voter.getStatus())
                .createdAt(voter.getCreatedAt())
                .build();
    }
}
