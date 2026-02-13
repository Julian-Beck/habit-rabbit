package org.example.habitrabbit.Exceptions;

/**
 * Base class for all custom application-specific runtime exceptions.
 * <p>
 * All domain-related exceptions in the application (e.g. validation,
 * authorization, persistence, not found, conflict) extend this class.
 * </p>
 *
 * <p>
 * These exceptions are centrally handled by {@code RestExceptionHandler},
 * which maps them to appropriate HTTP status codes.
 * </p>
 *
 * <p>
 * Extending {@code RuntimeException} allows exceptions to propagate
 * without mandatory try-catch blocks in service and controller layers.
 * </p>
 */
public abstract class AppException extends RuntimeException {

    /**
     * Creates a new {@code AppException} with a descriptive error message.
     *
     * @param message the error message explaining the failure
     */
    public AppException(String message) {
        super(message);
    }

    /**
     * Creates a new {@code AppException} with a descriptive error message
     * and an underlying cause.
     *
     * @param message the error message explaining the failure
     * @param cause   the original exception that caused this error
     */
    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
