package org.example.habitrabbit.Services;

import org.example.habitrabbit.Exceptions.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service responsible for managing session cookies and user authentication state.
 *
 * <p>
 * Active sessions are stored in-memory by mapping randomly generated cookie values
 * to authenticated user IDs. Sessions are not persistent and will be lost when
 * the application restarts. This implementation is intended for single-instance
 * deployments and simple authentication scenarios.
 * </p>
 */
@Service
public class CookieService {
    private static final Logger log = LoggerFactory.getLogger(CookieService.class);

    private final Map<String, Long> activeCookies = new ConcurrentHashMap<>();

    public CookieService() {}

    /**
     * Creates a new session for the given user.
     *
     * <p>
     * Generates a random UUID as session identifier, stores it in the in-memory
     * session map and returns the cookie value.
     * </p>
     *
     * @param userId the authenticated user id
     * @return generated session cookie value
     * @throws UnauthorizedException if {@code userId} is null or invalid
     */
    public String createCookie(Long userId) {
        if (userId == null || userId <= 0) {
            throw new UnauthorizedException("Invalid userId for session creation.");
        }

        String newCookie = UUID.randomUUID().toString();
        activeCookies.put(newCookie, userId);

        log.debug("Session created for userId={}", userId);

        return newCookie;
    }

    /**
     * Deletes an active session associated with the provided cookie header.
     *
     * <p>
     * If no valid session cookie is found, the method returns silently.
     * </p>
     *
     * @param cookieHeader raw HTTP {@code Cookie} header
     */
    public void deleteCookie(String cookieHeader) {
        String cookieValue = getCookieValue(cookieHeader, "habitrabbit");
        if (cookieValue == null) {
            log.debug("Delete cookie requested but no habitrabbit cookie found.");
            return;
        }

        boolean removed = activeCookies.remove(cookieValue) != null;

        log.debug("Session delete attempted: removed={}", removed);

    }

    /**
     * Resolves a session cookie to its associated user id.
     *
     * @param cookieHeader raw HTTP {@code Cookie} header
     * @return the user id if the session is active; otherwise {@code null}
     */
    public Long getUserIdIfActive(String cookieHeader) {
        String c = getCookieValue(cookieHeader, "habitrabbit");
        return c == null ? null : activeCookies.get(c);
    }

    /**
     * Resolves and validates a session cookie.
     *
     * <p>
     * Intended for controller-level authentication enforcement.
     * Throws an exception if the session is missing or invalid.
     * </p>
     *
     * @param cookieHeader raw HTTP {@code Cookie} header
     * @return authenticated user id
     * @throws UnauthorizedException if the session is invalid or missing
     */
    public long requireUserId(String cookieHeader) {
        Long userId = getUserIdIfActive(cookieHeader);

        if (userId == null || userId <= 0) {
            log.warn("Unauthorized access attempt - invalid or missing session.");
            throw new UnauthorizedException("Session invalid or missing.");
        }

        return userId;
    }

    /**
     * Generates a formatted {@code Set-Cookie} header value for the session.
     *
     * <p>
     * The cookie name is fixed to {@code habitrabbit}, uses the provided path,
     * a max-age of 3600 seconds and {@code SameSite=Strict}.
     * </p>
     *
     * @param cookie   cookie value
     * @param path     cookie path
     * @param httpOnly whether the {@code HttpOnly} flag should be set
     * @return formatted {@code Set-Cookie} header value
     */
    public String getCookieConfiguration(String cookie, String path, boolean httpOnly) {
        return String.format(
                "habitrabbit=%s; Path=%s; %s Max-Age=3600; SameSite=Strict",
                cookie,
                path,
                httpOnly ? "HttpOnly;" : ""
        );
    }

    /**
     * Extracts the value of a named cookie from a raw HTTP {@code Cookie} header.
     *
     * <p>
     * Performs simple string-based parsing and does not implement
     * a full RFC-compliant cookie parser.
     * </p>
     *
     * @param cookieHeader raw HTTP {@code Cookie} header
     * @param cookieName   name of the cookie to extract
     * @return cookie value if found; otherwise {@code null}
     */
    private String getCookieValue(String cookieHeader, String cookieName) {
        if (cookieHeader == null || cookieHeader.isBlank()) {
            return null;
        }

        String[] cookies = cookieHeader.split(";");

        for (String cookie : cookies) {
            String trimmed = cookie.trim();
            if (trimmed.startsWith(cookieName + "=")) {
                return trimmed.substring((cookieName + "=").length());
            }
        }

        return null;
    }
}
