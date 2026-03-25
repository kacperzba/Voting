package org.voting.api.model.response;

import java.time.OffsetDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class VoteResponse {
    private Long id;
    private Long voterId;
    private Long electionId;
    private Long optionId;
    private OffsetDateTime createdAt;
}
