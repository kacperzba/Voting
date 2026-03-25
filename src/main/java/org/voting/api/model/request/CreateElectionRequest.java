package org.voting.api.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateElectionRequest {

    @NotBlank
    @Size(max = 255)
    private String name;
}
