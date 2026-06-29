package com.firstclub.membership.api.dto.response;

import java.time.Instant;
import java.util.List;

/** Consistent error envelope returned for every failed request. */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String code,
        String message,
        String path,
        List<String> details) {
}
