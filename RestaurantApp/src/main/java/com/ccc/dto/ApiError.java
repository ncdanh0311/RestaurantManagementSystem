package com.ccc.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiError {

    private final Instant timestamp;
    private final int status;
    private final String message;

    public static ApiError of(int status, String message) {
        return new ApiError(Instant.now(), status, message);
    }
}
