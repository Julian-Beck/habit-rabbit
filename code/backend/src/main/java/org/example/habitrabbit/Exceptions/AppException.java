package org.example.habitrabbit.Exceptions;

/**
 * Base class for all custom application-specific runtime exceptions.
 *
 * <p>
 * All application-specific exceptions (e.g. validation, authorization,
 * persistence, not found, conflict) extend this class.
 * </p>
 *
 * <p>
 * These exceptions are centrally handled by
 * {@link org.example.habitrabbit.Controllers.RestExceptionHandler},
 * which maps them to appropriate HTTP status codes and structured error responses.
 * </p>
 *
 * <p>
 * Extending {@link RuntimeException} allows exceptions to propagate
 * without mandatory try-catch blocks in service and controller layers,
 * keeping the business logic clean and readable.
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
