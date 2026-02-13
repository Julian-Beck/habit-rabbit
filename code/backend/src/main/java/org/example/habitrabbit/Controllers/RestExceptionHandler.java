package org.example.habitrabbit.Controllers;
import org.example.habitrabbit.Exceptions.NotFoundException;
import org.example.habitrabbit.Exceptions.PersistenceException;
import org.example.habitrabbit.Exceptions.ValidationException;
import org.example.habitrabbit.Exceptions.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;


/**
 * Global exception handler for the REST API.
 * <p>
 * Intercepts custom {@link AppException} instances thrown by controllers or services
 * and maps them to appropriate HTTP status codes.
 * Ensures consistent JSON error responses across the application.
 * </p>
 *
 * <p>
 * The response body format is:
 * <pre>
 * {
 *   "error": "error message"
 * }
 * </pre>
 * </p>
 */
@RestControllerAdvice
public class RestExceptionHandler {

    /**
     * Handles all custom {@link AppException} types and maps them to
     * corresponding HTTP status codes.
     *
     * <ul>
     *     <li>{@link ValidationException} → 400 Bad Request</li>
     *     <li>{@link UnauthorizedException} → 401 Unauthorized</li>
     *     <li>{@link ForbiddenException} → 403 Forbidden</li>
     *     <li>{@link NotFoundException} → 404 Not Found</li>
     *     <li>{@link ConflictException} → 409 Conflict</li>
     *     <li>{@link PersistenceException} → 500 Internal Server Error</li>
     * </ul>
     *
     * @param ex the thrown {@link AppException}
     * @return a {@link ResponseEntity} containing the mapped HTTP status and error message
     */
    @ExceptionHandler(AppException.class)
    public ResponseEntity<Map<String, String>> handleApp(AppException ex) {

        HttpStatus status =
                ex instanceof ValidationException ? HttpStatus.BAD_REQUEST :
                        ex instanceof UnauthorizedException ? HttpStatus.UNAUTHORIZED :
                                ex instanceof ForbiddenException ? HttpStatus.FORBIDDEN :
                                        ex instanceof NotFoundException ? HttpStatus.NOT_FOUND :
                                                ex instanceof ConflictException ? HttpStatus.CONFLICT :
                                                                HttpStatus.INTERNAL_SERVER_ERROR;

        return ResponseEntity.status(status).body(Map.of("error", ex.getMessage()));
    }

    /**
     * Fallback handler for all unexpected exceptions
     * (e.g., programming errors, NullPointerException, etc.).
     *
     * Prevents internal implementation details from leaking to the client.
     *
     * @param ex the unexpected exception
     * @return HTTP 500 Internal Server Error with a generic message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleOther(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Internal server error"));
    }
}
