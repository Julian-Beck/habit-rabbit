package org.example.habitrabbit.Exceptions;

/**
 * Thrown when an authenticated user attempts to access or modify
 * a resource they do not own.
 *
 * <p>
 * Represents authorization failures (HTTP 403 Forbidden).
 * The user is authenticated, but lacks permission to access
 * the requested resource.
 * </p>
 *
 * <p>
 * Typical examples:
 * <ul>
 *     <li>Accessing another user's habit</li>
 *     <li>Modifying a category not owned by the user</li>
 *     <li>Deleting a resource without ownership</li>
 * </ul>
 * </p>
 *
 * <p>
 * Handled globally by
 * {@link org.example.habitrabbit.Controllers.RestExceptionHandler}
 * and mapped to HTTP status {@code 403 Forbidden}.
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
