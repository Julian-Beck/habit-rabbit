package org.example.habitrabbit.Exceptions;

/**
 * Thrown when a requested resource cannot be found.
 *
 * <p>
 * Represents client-side lookup failures (HTTP 404 Not Found),
 * meaning the requested entity does not exist or is not accessible
 * in the current context.
 * </p>
 *
 * <p>
 * Typical examples:
 * <ul>
 *     <li>User not found</li>
 *     <li>Habit not found</li>
 *     <li>Category not found</li>
 *     <li>Tracker entry not found</li>
 * </ul>
 * </p>
 *
 * <p>
 * Handled globally by
 * {@link org.example.habitrabbit.Controllers.RestExceptionHandler}
 * and mapped to HTTP status {@code 404 Not Found}.
 * </p>
 */
public class NotFoundException extends AppException {

    /**
     * Creates a new {@code NotFoundException} with the specified message.
     *
     * @param message a descriptive error message explaining which resource was not found
     */
    public NotFoundException(String message) {
        super(message);
    }
}
