package org.voting.domain.service;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.voting.api.model.request.AddElectionOptionRequest;
import org.voting.api.model.request.CreateElectionRequest;
import org.voting.api.model.response.ElectionOptionResponse;
import org.voting.api.model.response.ElectionResponse;
import org.voting.api.model.response.ElectionResultItemResponse;
import org.voting.api.model.response.ElectionResultsResponse;
import org.voting.api.model.request.UpdateElectionStatusRequest;
import org.voting.domain.exception.BusinessException;
import org.voting.domain.repository.ElectionOptionRepository;
import org.voting.domain.repository.ElectionRepository;
import org.voting.domain.repository.VoteRepository;
import org.voting.domain.entity.ElectionEntity;
import org.voting.domain.entity.ElectionOptionEntity;
import org.voting.domain.entity.ElectionStatus;
import org.voting.domain.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ElectionService {

    private final ElectionRepository electionRepository;
    private final ElectionOptionRepository electionOptionRepository;
    private final VoteRepository voteRepository;

    @Transactional
    public ElectionResponse create(CreateElectionRequest request) {

        log.info("Creating election name={}", request.getName());

        ElectionEntity election = new ElectionEntity();
        election.setName(request.getName());
        election.setStatus(ElectionStatus.DRAFT);
        election.setCreatedAt(OffsetDateTime.now());

        ElectionEntity saved = electionRepository.save(election);

        log.info("Election created: electionId={}, name={}", saved.getId(), saved.getName());

        return map(saved, List.of());
    }

    @Transactional
    public ElectionResponse addOption(Long electionId, AddElectionOptionRequest request) {

        log.info("Adding option to election: electionId={}, optionName={}", electionId, request.getName());

        ElectionEntity election = getElectionEntity(electionId);

        if (election.getStatus() != ElectionStatus.DRAFT) {
            log.warn("Attempt to add option to non-draft election: electionId={}, status={}",
                    election.getId(), election.getStatus());
            throw new BusinessException("Cannot add options to election that is not in DRAFT status");
        }

        if (electionOptionRepository.existsByElectionIdAndNameIgnoreCase(electionId, request.getName())) {
            log.warn("Duplicate election option name: electionId={}, optionName={}", electionId, request.getName());
            throw new BusinessException("Option with given name already exists in this election");
        }

        ElectionOptionEntity option = new ElectionOptionEntity();
        option.setElection(election);
        option.setName(request.getName());
        electionOptionRepository.save(option);

        log.info("Option added: electionId={}, optionName={}", electionId, request.getName());

        return getById(electionId);
    }

    @Transactional
    public ElectionResponse updateStatus(Long electionId, UpdateElectionStatusRequest request) {

        log.info("Updating election status: electionId={}, newStatus={}", electionId, request.getStatus());

        ElectionEntity election = getElectionEntity(electionId);
        validateStatusTransition(election.getStatus(), request.getStatus());
        election.setStatus(request.getStatus());

        ElectionEntity saved = electionRepository.save(election);

        log.info("Election status updated: electionId={}, status={}", saved.getId(), saved.getStatus());

        List<ElectionOptionResponse> options = electionOptionRepository.findAllByElectionId(saved.getId())
                .stream()
                .map(this::mapOption)
                .toList();

        return map(saved, options);
    }

    @Transactional(readOnly = true)
    public List<ElectionResponse> getAll() {

        log.debug("Fetching all elections");

        List<ElectionEntity> elections = electionRepository.findAll();
        if (elections.isEmpty()) {
            return List.of();
        }

        List<Long> electionIds = elections.stream()
                .map(ElectionEntity::getId)
                .toList();

        Map<Long, List<ElectionOptionResponse>> optionsByElectionId = electionOptionRepository.findAllByElectionIdIn(electionIds)
                .stream()
                .collect(Collectors.groupingBy(
                        option -> option.getElection().getId(),
                        Collectors.mapping(this::mapOption, Collectors.toList())
                ));

        return elections.stream()
                .map(election -> map(election, optionsByElectionId.getOrDefault(election.getId(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ElectionResponse getById(Long electionId) {

        log.debug("Fetching election by id={}", electionId);

        ElectionEntity election = getElectionEntity(electionId);
        List<ElectionOptionResponse> options = electionOptionRepository.findAllByElectionId(electionId)
                .stream()
                .map(this::mapOption)
                .toList();

        return map(election, options);
    }

    @Transactional(readOnly = true)
    public ElectionResultsResponse getResults(Long electionId) {

        log.info("Fetching election results: electionId={}", electionId);

        ElectionEntity election = getElectionEntity(electionId);
        List<ElectionOptionEntity> options = electionOptionRepository.findAllByElectionId(electionId);

        Map<Long, Long> votesByOptionId = new HashMap<>();
        for (Object[] row : voteRepository.countVotesByElectionId(electionId)) {
            Long optionId = (Long) row[0];
            Long count = (Long) row[1];
            votesByOptionId.put(optionId, count);
        }

        List<ElectionResultItemResponse> results = options.stream()
                .map(option -> ElectionResultItemResponse.builder()
                        .optionId(option.getId())
                        .optionName(option.getName())
                        .votesCount(votesByOptionId.getOrDefault(option.getId(), 0L))
                        .build())
                .toList();

        log.info("Election results calculated: electionId={}, optionsCount={}", electionId, results.size());

        return ElectionResultsResponse.builder()
                .electionId(election.getId())
                .electionName(election.getName())
                .results(results)
                .build();
    }

    public ElectionEntity getElectionEntity(Long electionId) {
        return electionRepository.findById(electionId)
                .orElseThrow(() -> {
                    log.warn("Election not found: electionId={}", electionId);
                    return new NotFoundException("Election not found: " + electionId);
                });
    }

    public ElectionOptionEntity getElectionOptionEntity(Long optionId) {
        return electionOptionRepository.findById(optionId)
                .orElseThrow(() -> {
                    log.warn("Election option not found: optionId={}", optionId);
                    return new NotFoundException("Election option not found: " + optionId);
                });
    }

    private void validateStatusTransition(ElectionStatus currentStatus, ElectionStatus newStatus) {
        if (currentStatus == ElectionStatus.CLOSED && newStatus != ElectionStatus.CLOSED) {
            throw new BusinessException("Closed election cannot be reopened");
        }

        if (currentStatus == ElectionStatus.ACTIVE && newStatus == ElectionStatus.DRAFT) {
            throw new BusinessException("Active election cannot be moved back to draft");
        }
    }

    private ElectionResponse map(ElectionEntity election, List<ElectionOptionResponse> options) {
        return ElectionResponse.builder()
                .id(election.getId())
                .name(election.getName())
                .status(election.getStatus())
                .createdAt(election.getCreatedAt())
                .options(options)
                .build();
    }

    private ElectionOptionResponse mapOption(ElectionOptionEntity option) {
        return ElectionOptionResponse.builder()
                .id(option.getId())
                .name(option.getName())
                .build();
    }
}
