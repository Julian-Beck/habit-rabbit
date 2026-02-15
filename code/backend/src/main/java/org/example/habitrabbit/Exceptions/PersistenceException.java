package org.example.habitrabbit.Exceptions;

/**
 * Thrown when a database or persistence-related operation fails.
 * <p>
 * This exception represents server-side errors (HTTP 500 Internal Server Error),
 * such as:
 * <ul>
 *     <li>Database save failures</li>
 *     <li>Delete operation errors</li>
 *     <li>Unexpected repository exceptions</li>
 * </ul>
 * </p>
 *
 * <p>
 * The original exception is wrapped as the cause to preserve the
 * technical error details for debugging purposes.
 * </p>
 *
 * <p>
 * Handled globally by {@code RestExceptionHandler} and mapped to
 * HTTP status 500 (Internal Server Error).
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
