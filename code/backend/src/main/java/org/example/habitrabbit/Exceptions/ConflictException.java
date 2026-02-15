package org.example.habitrabbit.Exceptions;

/**
 * Thrown when a request conflicts with the current state of a resource.
 *
 * <p>
 * Represents client-triggered state conflicts (HTTP 409 Conflict),
 * for example:
 * <ul>
 *     <li>Registering a user with an already existing username</li>
 *     <li>Creating a category with a duplicate name</li>
 *     <li>Marking a habit as done when it is already marked for that date</li>
 * </ul>
 * </p>
 *
 * <p>
 * Handled globally by
 * {@link org.example.habitrabbit.Controllers.RestExceptionHandler}
 * and mapped to HTTP status {@code 409 Conflict}.
 * </p>
 */
public class ConflictException extends AppException {

    /**
     * Creates a new {@code ConflictException} with the specified message.
     *
     * @param message a descriptive error message explaining the conflict
     */
    public ConflictException(String message) {
        super(message);
    }
}
