package org.voting.api.model.response;

import java.time.OffsetDateTime;

import lombok.Builder;
import lombok.Getter;
import org.voting.domain.entity.VoterStatus;

@Getter
@Builder
public class VoterResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private VoterStatus status;
    private OffsetDateTime createdAt;
}
