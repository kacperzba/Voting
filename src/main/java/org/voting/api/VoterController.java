package org.voting.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.voting.api.model.request.CreateVoterRequest;
import org.voting.api.model.request.UpdateVoterStatusRequest;
import org.voting.api.model.response.VoterResponse;
import org.voting.domain.service.VoterService;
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
@RequestMapping("/api/v1/voters")
@RequiredArgsConstructor
public class VoterController {

    private final VoterService voterService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VoterResponse create(@Valid @RequestBody CreateVoterRequest request) {
        return voterService.create(request);
    }

    @PatchMapping("/{voterId}/status")
    public VoterResponse updateStatus(@PathVariable Long voterId,
                                      @Valid @RequestBody UpdateVoterStatusRequest request) {
        return voterService.updateStatus(voterId, request);
    }

    @GetMapping("/{voterId}")
    public VoterResponse getById(@PathVariable Long voterId) {
        return voterService.getById(voterId);
    }
}
