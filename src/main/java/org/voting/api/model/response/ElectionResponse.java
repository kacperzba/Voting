package org.voting.api.model.response;

import java.time.OffsetDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Getter;
import org.voting.domain.entity.ElectionStatus;

@Getter
@Builder
public class ElectionResponse {
    private Long id;
    private String name;
    private ElectionStatus status;
    private OffsetDateTime createdAt;
    private List<ElectionOptionResponse> options;
}