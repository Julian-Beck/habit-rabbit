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
 * This class intercepts exceptions thrown by any controller and maps them
 * to appropriate HTTP status codes based on the exception message.
 */
@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<Map<String, String>> handleApp(AppException ex) {

        HttpStatus status =
                ex instanceof ValidationException ? HttpStatus.BAD_REQUEST :
                        ex instanceof UnauthorizedException ? HttpStatus.UNAUTHORIZED :
                                ex instanceof ForbiddenException ? HttpStatus.FORBIDDEN :
                                        ex instanceof NotFoundException ? HttpStatus.NOT_FOUND :
                                                ex instanceof ConflictException ? HttpStatus.CONFLICT :
                                                        ex instanceof PersistenceException ? HttpStatus.INTERNAL_SERVER_ERROR :
                                                                HttpStatus.INTERNAL_SERVER_ERROR;

        return ResponseEntity.status(status).body(Map.of("error", ex.getMessage()));
    }

    // Fallback für alles, was du NICHT erwartest (Bug/NullPointer/etc.)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleOther(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Internal server error"));
    }
}
