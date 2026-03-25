package org.voting.api.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.voting.domain.entity.VoterStatus;

@Getter
@Setter
public class UpdateVoterStatusRequest {

    @NotNull
    private VoterStatus status;
}
