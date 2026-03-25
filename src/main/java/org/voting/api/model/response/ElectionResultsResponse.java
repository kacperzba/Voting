package org.voting.api.model.response;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ElectionResultsResponse {
    private Long electionId;
    private String electionName;
    private List<ElectionResultItemResponse> results;
}
