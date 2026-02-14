package org.example.habitrabbit.Controllers;

import java.time.Instant;
import java.util.Map;

/**
 * Standard error payload returned by the API.
 *
 * @param status      HTTP status code
 * @param error       HTTP status reason phrase (e.g. "Bad Request")
 * @param message     human-readable error message
 * @param path        request path (e.g. "/api/users/1")
 * @param timestamp   ISO instant timestamp
 * @param fieldErrors optional map of field -> validation message
 */
public record ApiError(
        int status,
        String error,
        String message,
        String path,
        Instant timestamp,
        Map<String, String> fieldErrors
) {
    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(status, error, message, path, Instant.now(), Map.of());
    }

    public static ApiError of(int status, String error, String message, String path, Map<String, String> fieldErrors) {
        return new ApiError(status, error, message, path, Instant.now(), fieldErrors == null ? Map.of() : fieldErrors);
    }
}
