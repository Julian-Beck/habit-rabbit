package org.example.habitrabbit.Exceptions;

/**
 * Thrown when a request contains invalid, inconsistent, or missing input data.
 *
 * <p>
 * Represents client-side validation failures (HTTP 400 Bad Request).
 * This includes manual business validation performed in the service layer.
 * </p>
 *
 * <p>
 * Typical examples:
 * <ul>
 *     <li>Blank or null fields (e.g., username, password, name)</li>
 *     <li>Invalid IDs (e.g., less than or equal to zero)</li>
 *     <li>Malformed or incomplete request bodies</li>
 * </ul>
 * </p>
 *
 * <p>
 * Unlike framework-level validation exceptions (e.g. Bean Validation),
 * this exception is explicitly thrown by application logic when business
 * constraints are violated.
 * </p>
 *
 * <p>
 * Handled globally by
 * {@link org.example.habitrabbit.Controllers.RestExceptionHandler}
 * and mapped to HTTP status {@code 400 Bad Request}.
 * </p>
 */
public class ValidationException extends AppException {

    /**
     * Creates a new {@code ValidationException} with the specified message.
     *
     * @param message a descriptive error message explaining the validation failure
     */
    public ValidationException(String message) {
        super(message);
    }
}
