package org.voting.api;

import jakarta.validation.Valid;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.voting.api.model.request.AddElectionOptionRequest;
import org.voting.api.model.request.CreateElectionRequest;
import org.voting.api.model.response.ElectionResponse;
import org.voting.api.model.response.ElectionResultsResponse;
import org.voting.api.model.request.UpdateElectionStatusRequest;
import org.voting.domain.service.ElectionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/elections")
@RequiredArgsConstructor
public class ElectionController {

    private final ElectionService electionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ElectionResponse create(@Valid @RequestBody CreateElectionRequest request) {
        return electionService.create(request);
    }

    @PostMapping("/{electionId}/options")
    public ElectionResponse addOption(@PathVariable Long electionId,
                                      @Valid @RequestBody AddElectionOptionRequest request) {
        return electionService.addOption(electionId, request);
    }

    @PatchMapping("/{electionId}/status")
    public ElectionResponse updateStatus(@PathVariable Long electionId,
                                         @Valid @RequestBody UpdateElectionStatusRequest request) {
        return electionService.updateStatus(electionId, request);
    }

    @GetMapping
    public List<ElectionResponse> getAll() {
        return electionService.getAll();
    }

    @GetMapping("/{electionId}")
    public ElectionResponse getById(@PathVariable Long electionId) {
        return electionService.getById(electionId);
    }

    @GetMapping("/{electionId}/results")
    public ElectionResultsResponse getResults(@PathVariable Long electionId) {
        return electionService.getResults(electionId);
    }
}