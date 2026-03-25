package org.voting.api.model.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ElectionOptionResponse {
    private Long id;
    private String name;
}
