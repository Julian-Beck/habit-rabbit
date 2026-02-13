package org.example.habitrabbit.Services;

import org.example.habitrabbit.Exceptions.UnauthorizedException;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service responsible for managing session cookies and user authentication state.
 *
 * <p>
 * Stores active sessions in-memory by mapping randomly generated cookie values
 * to authenticated user IDs.
 * </p>
 *
 * <p>
 * ⚠ Note: This implementation is not production-ready.
 * Sessions are lost on application restart and are not distributed.
 * </p>
 */
@Service
public class CookieService {
    private static CookieService instance;

    private static final Map<String, Long> activeCookies = new ConcurrentHashMap<>();

    private CookieService() {
    }

    /**
     * Returns the singleton instance of this service.
     *
     * @return the CookieService instance
     */
    public static CookieService getInstance() {
        if (instance == null) instance = new CookieService();
        return instance;
    }

    /**
     * Creates a new session cookie for a user.
     *
     * @param userId the authenticated user ID
     * @return generated cookie value
     */
    public String createCookie(Long userId) {
        String newCookie = UUID.randomUUID().toString();
        activeCookies.put(newCookie, userId);
        return newCookie;
    }

    /**
     * Deletes an active session cookie.
     *
     * @param cookieHeader the raw HTTP Cookie header
     * @return true if the session existed and was removed
     */
    public boolean deleteCookie(String cookieHeader) {
        String cookieValue = getCookieValue(cookieHeader, "habitrabbit");
        if (cookieValue == null) return false;
        return activeCookies.remove(cookieValue) != null;
    }

    /**
     * Returns the user ID associated with a session cookie.
     *
     * @param cookieHeader raw HTTP Cookie header
     * @return user ID or null if session does not exist
     */
    public Long getUserIdIfActive(String cookieHeader) {
        String c = getCookieValue(cookieHeader, "habitrabbit");
        return c == null ? null : activeCookies.get(c);
    }

    /**
     * Resolves and validates a session cookie.
     *
     * @param cookieHeader raw HTTP Cookie header
     * @return authenticated user ID
     * @throws UnauthorizedException if session is invalid or missing
     */
    public long requireUserId(String cookieHeader) {
        Long userId = getUserIdIfActive(cookieHeader);
        if (userId == null || userId <= 0) {
            throw new UnauthorizedException("Session invalid or missing.");
        }
        return userId;
    }

    /**
     * Generates a Set-Cookie header configuration string.
     *
     * @param cookie   cookie value
     * @param path     cookie path
     * @param httpOnly whether HttpOnly flag should be set
     * @return formatted Set-Cookie header value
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
     * Extracts a named cookie value from a raw Cookie header.
     *
     * @param cookieHeader raw HTTP Cookie header
     * @param cookieName   name of the cookie to extract
     * @return cookie value or null
     */
    private String getCookieValue(String cookieHeader, String cookieName) {
        if (cookieHeader != null) {
            String[] cookies = cookieHeader.split("; ");
            for (String cookie : cookies) {
                String[] cookieParts = cookie.split("=");
                if (cookieParts[0].equals(cookieName)) {
                    return cookieParts.length > 1 ? cookieParts[1] : null;
                }
            }
        }
        return null;
    }
}
