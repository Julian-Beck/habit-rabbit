package org.example.habitrabbit.Exceptions;

/**
 * Thrown when a database or persistence-related operation fails.
 *
 * <p>
 * Represents server-side infrastructure failures
 * (HTTP 500 Internal Server Error), for example:
 * <ul>
 *     <li>Database save failures</li>
 *     <li>Delete operation errors</li>
 *     <li>Unexpected repository exceptions</li>
 * </ul>
 * </p>
 *
 * <p>
 * The original exception is wrapped as the cause in order to preserve
 * technical details for logging and debugging while returning a
 * sanitized error response to the client.
 * </p>
 *
 * <p>
 * Handled globally by
 * {@link org.example.habitrabbit.Controllers.RestExceptionHandler}
 * and mapped to HTTP status {@code 500 Internal Server Error}.
 * </p>
 */
public class PersistenceException extends AppException {

    /**
     * Creates a new {@code PersistenceException} with the specified message
     * and root cause.
     *
     * @param message a descriptive error message explaining the persistence failure
     * @param cause   the underlying exception that caused the failure
     */
    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
