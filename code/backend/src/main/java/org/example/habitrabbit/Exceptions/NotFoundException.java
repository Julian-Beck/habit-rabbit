package org.example.habitrabbit.Exceptions;

/**
 * Thrown when a requested resource does not exist.
 * <p>
 * This exception represents client-side lookup errors (HTTP 404 Not Found),
 * such as:
 * <ul>
 *     <li>User not found</li>
 *     <li>Habit not found</li>
 *     <li>Category not found</li>
 *     <li>Tracker entry not found</li>
 * </ul>
 * </p>
 *
 * <p>
 * Handled globally by {@code RestExceptionHandler} and mapped to
 * HTTP status 404 (Not Found).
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
