package org.voting.domain.exception;

import java.time.OffsetDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApiErrorResponse {
    private String code;
    private String message;
    private OffsetDateTime timestamp;
    private List<String> details;
}
