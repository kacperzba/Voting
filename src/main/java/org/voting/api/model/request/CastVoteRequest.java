package org.voting.api.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CastVoteRequest {

    @NotNull
    private Long voterId;

    @NotNull
    private Long electionId;

    @NotNull
    private Long optionId;
}
