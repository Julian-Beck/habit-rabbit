package org.example.habitrabbit.Controllers;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntime(RuntimeException ex) {
        String msg = ex.getMessage();
        msg = (msg == null) ? "" : msg.trim();

        if (msg.equalsIgnoreCase("Forbidden")) return ResponseEntity.status(403).body(msg);

        String m = msg.toLowerCase();

        if (m.contains("not found")) return ResponseEntity.status(404).body(msg);
        if (m.contains("already exists")) return ResponseEntity.status(409).body(msg);
        if (m.contains("must not be blank")) return ResponseEntity.status(400).body(msg);

        return ResponseEntity.status(500).body(msg);

    }
}
