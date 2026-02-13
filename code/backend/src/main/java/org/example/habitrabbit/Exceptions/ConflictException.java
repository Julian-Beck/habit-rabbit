package org.example.habitrabbit.Exceptions;

/**
 * Thrown when a request conflicts with the current state of a resource.
 * <p>
 * This exception represents client-side conflicts (HTTP 409 Conflict),
 * such as:
 * <ul>
 *     <li>Creating a user with an already existing username</li>
 *     <li>Creating a category with a duplicate name</li>
 *     <li>Marking a habit as done when it is already marked for that date</li>
 * </ul>
 * </p>
 *
 * <p>
 * Handled globally by {@code RestExceptionHandler} and mapped to
 * HTTP status 409 (Conflict).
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
