package org.example.habitrabbit.Exceptions;

/**
 * Thrown when an authenticated user attempts to access or modify
 * a resource they do not own.
 * <p>
 * This exception represents authorization errors (HTTP 403 Forbidden),
 * such as:
 * <ul>
 *     <li>Accessing another user's habit</li>
 *     <li>Modifying a category not owned by the user</li>
 *     <li>Deleting a resource without ownership</li>
 * </ul>
 * </p>
 *
 * <p>
 * Handled globally by {@code RestExceptionHandler} and mapped to
 * HTTP status 403 (Forbidden).
 * </p>
 */
public class ForbiddenException extends AppException {

    /**
     * Creates a new {@code ForbiddenException} with the specified message.
     *
     * @param message a descriptive error message explaining the authorization failure
     */
    public ForbiddenException(String message) {
        super(message);
    }
}
