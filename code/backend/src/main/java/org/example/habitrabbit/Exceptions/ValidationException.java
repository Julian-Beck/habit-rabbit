package org.example.habitrabbit.Exceptions;

/**
 * Thrown when a request contains invalid or missing input data.
 * <p>
 * This exception represents client-side errors (HTTP 400 Bad Request),
 * such as:
 * <ul>
 *     <li>Blank or null fields (e.g., username, password, name)</li>
 *     <li>Invalid IDs (e.g., less than or equal to zero)</li>
 *     <li>Malformed or incomplete request bodies</li>
 * </ul>
 * </p>
 *
 * <p>
 * Handled globally by {@code RestExceptionHandler} and mapped to
 * HTTP status 400 (Bad Request).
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
