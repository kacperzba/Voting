package org.voting.api.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddElectionOptionRequest {

    @NotBlank
    @Size(max = 255)
    private String name;
}
