package org.voting.api.model.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ElectionResultItemResponse {
    private Long optionId;
    private String optionName;
    private Long votesCount;
}
