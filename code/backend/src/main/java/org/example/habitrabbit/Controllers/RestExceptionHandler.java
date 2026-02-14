package org.example.habitrabbit.Controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.example.habitrabbit.Exceptions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for the REST API.
 *
 * <p>
 * Intercepts exceptions thrown by controllers/services and maps them to consistent HTTP responses.
 * Ensures uniform error payloads across all endpoints (including @Valid errors and malformed JSON).
 * </p>
 *
 * <p>Response body format (always JSON):</p>
 * <pre>
 * {
 *   "error": "message",
 *   "status": 400,
 *   "fieldErrors": { "field": "reason" } // optional
 * }
 * </pre>
 */
@RestControllerAdvice
public class RestExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(RestExceptionHandler.class);

    /**
     * Handles all custom {@link AppException} types and maps them to HTTP status codes.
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
     * @return response containing mapped HTTP status and error message
     */
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiError> handleApp(AppException ex, HttpServletRequest request) {
        HttpStatus status =
                ex instanceof ValidationException ? HttpStatus.BAD_REQUEST :
                        ex instanceof UnauthorizedException ? HttpStatus.UNAUTHORIZED :
                                ex instanceof ForbiddenException ? HttpStatus.FORBIDDEN :
                                        ex instanceof NotFoundException ? HttpStatus.NOT_FOUND :
                                                ex instanceof ConflictException ? HttpStatus.CONFLICT :
                                                        HttpStatus.INTERNAL_SERVER_ERROR;

        String path = request.getRequestURI();
        ApiError body = ApiError.of(status.value(), status.getReasonPhrase(), ex.getMessage(), path);

        if (status.is5xxServerError()) {
            log.error("API error {} {} - {}", status.value(), path, ex.getMessage(), ex);
        } else {
            log.warn("API error {} {} - {}", status.value(), path, ex.getMessage());
        }

        return ResponseEntity.status(status).body(body);
    }

    /**
     * Handles DTO validation errors triggered by {@code @Valid} (400 Bad Request).
     *
     * @param ex validation exception thrown by Spring
     * @return response containing a generic message and per-field error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fe.getField(), fe.getDefaultMessage());
        }

        HttpStatus status = HttpStatus.BAD_REQUEST;
        String path = request.getRequestURI();

        log.warn("Validation failed {} - {}", path, fieldErrors);

        ApiError body = ApiError.of(
                status.value(),
                status.getReasonPhrase(),
                "Validation failed",
                path,
                fieldErrors
        );

        return ResponseEntity.status(status).body(body);
    }

    /**
     * Handles invalid or missing JSON request bodies (400 Bad Request).
     *
     * @param ex thrown when the request body cannot be parsed
     * @return response with a generic message (no internal details leaked)
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String path = request.getRequestURI();

        log.warn("Malformed JSON request body {}", path);

        ApiError body = ApiError.of(
                status.value(),
                status.getReasonPhrase(),
                "Malformed JSON request body",
                path
        );

        return ResponseEntity.status(status).body(body);
    }

    /**
     * Handles bean validation errors not covered by {@code @Valid} on request bodies,
     * e.g. violations on {@code @PathVariable} / {@code @RequestParam} like {@code @Min(1)}.
     *
     * @param ex validation exception thrown by bean validation
     * @return HTTP 400 with a consistent error payload
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (ConstraintViolation<?> v : ex.getConstraintViolations()) {
            // propertyPath contains something like: "getById.habitId"
            fieldErrors.put(v.getPropertyPath().toString(), v.getMessage());
        }

        HttpStatus status = HttpStatus.BAD_REQUEST;
        String path = request.getRequestURI();

        log.warn("Constraint violation {} - {}", path, fieldErrors);

        ApiError body = ApiError.of(
                status.value(),
                status.getReasonPhrase(),
                "Validation failed",
                path,
                fieldErrors
        );

        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String path = request.getRequestURI();

        String name = ex.getName(); // Parametername
        log.warn("Type mismatch {} - parameter '{}' value='{}'", path, name, ex.getValue());

        ApiError body = ApiError.of(
                status.value(),
                status.getReasonPhrase(),
                "Invalid parameter: " + name,
                path
        );

        return ResponseEntity.status(status).body(body);
    }



    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiError> handleMissingHeader(MissingRequestHeaderException ex, HttpServletRequest request) {
        String header = ex.getHeaderName();
        String path = request.getRequestURI();

        // Cookie fehlt = nicht eingeloggt => 401 (wie du es willst)
        if ("Cookie".equalsIgnoreCase(header)) {
            HttpStatus status = HttpStatus.UNAUTHORIZED;

            log.warn("Missing auth header {} - {}", path, header);

            ApiError body = ApiError.of(
                    status.value(),
                    status.getReasonPhrase(),
                    "Session invalid or missing.",
                    path
            );

            return ResponseEntity.status(status).body(body);
        }

        // andere Header fehlen => 400
        HttpStatus status = HttpStatus.BAD_REQUEST;

        log.warn("Missing header {} - {}", path, header);

        ApiError body = ApiError.of(
                status.value(),
                status.getReasonPhrase(),
                "Missing required header: " + header,
                path
        );

        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String path = request.getRequestURI();

        log.warn("Missing request param {} - {}", path, ex.getParameterName());

        ApiError body = ApiError.of(
                status.value(),
                status.getReasonPhrase(),
                "Missing required parameter: " + ex.getParameterName(),
                path
        );

        return ResponseEntity.status(status).body(body);
    }



    /**
     * Fallback handler for all unexpected exceptions (500 Internal Server Error).
     *
     * <p>
     * Prevents internal implementation details from leaking to the client.
     * </p>
     *
     * @param ex unexpected exception
     * @return HTTP 500 with a generic message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(Exception ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String path = request.getRequestURI();

        log.error("Unexpected server error {} {}", status.value(), path, ex);

        ApiError body = ApiError.of(
                status.value(),
                status.getReasonPhrase(),
                "Internal server error",
                path
        );

        return ResponseEntity.status(status).body(body);
    }
}
