package org.voting.api.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.voting.domain.entity.ElectionStatus;

@Getter
@Setter
public class UpdateElectionStatusRequest {

    @NotNull
    private ElectionStatus status;
}
