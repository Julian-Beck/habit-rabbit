package org.example.habitrabbit.Exceptions;

/**
 * Thrown when authentication fails or a user is not properly authenticated.
 *
 * <p>
 * Represents authentication failures (HTTP 401 Unauthorized).
 * The client is not authenticated or provided invalid credentials.
 * </p>
 *
 * <p>
 * Typical examples:
 * <ul>
 *     <li>Invalid username or password during login</li>
 *     <li>Invalid or missing session cookie</li>
 *     <li>Incorrect password confirmation</li>
 * </ul>
 * </p>
 *
 * <p>
 * Unlike {@link ForbiddenException}, this exception indicates that
 * authentication itself failed (no valid identity established),
 * not that access was denied to an authenticated user.
 * </p>
 *
 * <p>
 * Handled globally by
 * {@link org.example.habitrabbit.Controllers.RestExceptionHandler}
 * and mapped to HTTP status {@code 401 Unauthorized}.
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
