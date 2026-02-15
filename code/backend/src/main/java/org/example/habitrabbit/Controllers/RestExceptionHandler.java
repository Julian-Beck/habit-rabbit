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
 *   "status": 400,
 *   "error": "Bad Request",
 *   "message": "Validation failed",
 *   "path": "/api/habit/create",
 *   "timestamp": "2026-02-15T12:34:56Z",
 *   "fieldErrors": { "name": "must not be blank" }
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
     * @param ex      the thrown {@link AppException}
     * @param request current HTTP request used to extract the request path
     * @return response containing mapped HTTP status and a consistent {@link ApiError} payload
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
     * @param request current HTTP request used to extract the request path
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
     * @param request current HTTP request used to extract the request path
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
     * @param request current HTTP request used to extract the request path
     * @param ex validation exception thrown by bean validation
     * @return HTTP 400 with a consistent error payload
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (ConstraintViolation<?> v : ex.getConstraintViolations()) {
            String fullPath = v.getPropertyPath().toString();
            String key = fullPath.contains(".") ? fullPath.substring(fullPath.lastIndexOf('.') + 1) : fullPath;
            fieldErrors.put(key, v.getMessage());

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

    /**
     * Handles type mismatches for request parameters and path variables (400 Bad Request),
     * e.g. when a non-numeric value is provided for a numeric parameter.
     *
     * @param ex      type mismatch exception
     * @param request current HTTP request used to extract the request path
     * @return HTTP 400 with a message referencing the invalid parameter name
     */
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

    /**
     * Handles missing required request headers.
     *
     * <p>
     * If the missing header is {@code Cookie}, the request is treated as an authentication failure
     * and returns 401 Unauthorized. All other missing headers result in 400 Bad Request.
     * </p>
     *
     * @param ex      missing header exception
     * @param request current HTTP request used to extract the request path
     * @return HTTP 401 for missing authentication cookie, otherwise HTTP 400
     */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiError> handleMissingHeader(MissingRequestHeaderException ex, HttpServletRequest request) {
        String header = ex.getHeaderName();
        String path = request.getRequestURI();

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

    /**
     * Handles missing required query parameters (400 Bad Request).
     *
     * @param ex      missing parameter exception
     * @param request current HTTP request used to extract the request path
     * @return HTTP 400 with a message referencing the missing parameter name
     */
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
     * @param request current HTTP request used to extract the request path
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
