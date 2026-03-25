package org.voting.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.voting.api.model.request.CastVoteRequest;
import org.voting.api.model.response.VoteResponse;
import org.voting.domain.service.VoteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/votes")
@RequiredArgsConstructor
public class VoteController {

    private final VoteService voteService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VoteResponse castVote(@Valid @RequestBody CastVoteRequest request) {
        return voteService.castVote(request);
    }
}
