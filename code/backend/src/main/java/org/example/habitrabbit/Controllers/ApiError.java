package org.example.habitrabbit.Controllers;

import java.time.Instant;
import java.util.Map;

/**
 * Standard error response payload returned by the REST API.
 *
 * <p>
 * Used by the global exception handler to provide consistent,
 * structured error responses for clients.
 * </p>
 *
 * @param status      HTTP status code (e.g. 400, 404, 500)
 * @param error       HTTP status reason phrase (e.g. "Bad Request")
 * @param message     human-readable error message
 * @param path        request path (e.g. "/api/users/1")
 * @param timestamp   timestamp of the error occurrence (ISO-8601 instant)
 * @param fieldErrors optional map of field name to validation error message;
 *                    empty if no field-specific validation errors exist
 */
public record ApiError(
        int status,
        String error,
        String message,
        String path,
        Instant timestamp,
        Map<String, String> fieldErrors
) {

    /**
     * Creates an {@link ApiError} without field-specific validation errors.
     *
     * @param status  HTTP status code
     * @param error   HTTP reason phrase
     * @param message human-readable error message
     * @param path    request path
     * @return new {@link ApiError} instance with current timestamp and empty fieldErrors
     */
    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(status, error, message, path, Instant.now(), Map.of());
    }

    /**
     * Creates an {@link ApiError} including field-specific validation errors.
     *
     * @param status      HTTP status code
     * @param error       HTTP reason phrase
     * @param message     human-readable error message
     * @param path        request path
     * @param fieldErrors map of field names to validation error messages;
     *                    {@code null} will be converted to an empty map
     * @return new {@link ApiError} instance with current timestamp
     */
    public static ApiError of(int status, String error, String message,
                              String path, Map<String, String> fieldErrors) {
        return new ApiError(status, error, message, path, Instant.now(),
                fieldErrors == null ? Map.of() : fieldErrors);
    }
}
