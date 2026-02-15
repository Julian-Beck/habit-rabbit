package org.example.habitrabbit.Exceptions;

/**
 * Thrown when authentication fails or a user is not properly authenticated.
 * <p>
 * This exception represents authentication errors (HTTP 401 Unauthorized),
 * such as:
 * <ul>
 *     <li>Invalid username or password during login</li>
 *     <li>Invalid or missing session cookie</li>
 *     <li>Incorrect password confirmation</li>
 * </ul>
 * </p>
 *
 * <p>
 * Handled globally by {@code RestExceptionHandler} and mapped to
 * HTTP status 401 (Unauthorized).
 * </p>
 */
public class UnauthorizedException extends AppException {

    /**
     * Creates a new {@code UnauthorizedException} with the specified message.
     *
     * @param message a descriptive error message explaining the authentication failure
     */
    public UnauthorizedException(String message) {
        super(message);
    }
}
