package org.example.habitrabbit.Controllers;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Global exception handler for the REST API.
 * This class intercepts exceptions thrown by any controller and maps them
 * to appropriate HTTP status codes based on the exception message.
 */
@RestControllerAdvice
public class RestExceptionHandler {

    /**
     * Handles RuntimeExceptions and translates them into meaningful HTTP responses.
     * It performs a string-based analysis of the error message to determine
     * the most suitable status code (400, 403, 404, 409, or 500).
     *
     * @param ex the caught RuntimeException
     * @return a ResponseEntity containing the error message and the corresponding HTTP status
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntime(RuntimeException ex) {
        String msg = ex.getMessage();
        msg = (msg == null) ? "" : msg.trim();

        // Check for specific access denial
        if (msg.equalsIgnoreCase("Forbidden")) return ResponseEntity.status(403).body(msg);

        String m = msg.toLowerCase();

        // Map common error phrases to HTTP status codes
        if (m.contains("not found")) return ResponseEntity.status(404).body(msg);
        if (m.contains("already exists")) return ResponseEntity.status(409).body(msg);
        if (m.contains("must not be blank")) return ResponseEntity.status(400).body(msg);

        // Fallback for unhandled internal server errors
        return ResponseEntity.status(500).body(msg);

    }
}
