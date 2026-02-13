package org.example.habitrabbit.Services;

import org.apache.catalina.User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Service responsible for managing session cookies and user authentication states.
 * This service follows the Singleton design pattern and maintains an in-memory
 * store of active session tokens.
 */
@Service
public class CookieService {
    private static CookieService instance;
    private static HashMap<String, Long> activeCookies;

    /**
     * Private constructor to prevent instantiation from outside the class.
     * Initializes the storage for active cookies.
     */
    private CookieService() {
        activeCookies = new HashMap<>();
    }

    /**
     * Provides the global point of access to the CookieService instance.
     *
     * @return the singleton instance of CookieService
     */
    public static CookieService getInstance() {
        if (instance == null) instance = new CookieService();
        return instance;
    }

    /**
     * Generates a new unique session cookie for a user and stores it.
     *
     * @param userId the unique identifier of the user
     * @return a randomly generated UUID string representing the session cookie
     */
    public String createCookie(Long userId) {
        String newCookie = UUID.randomUUID().toString();
        activeCookies.put(newCookie, userId);
        return newCookie;
    }

    /**
     * Removes a session cookie from the active storage, effectively logging the user out.
     *
     * @param cookie the raw cookie header string containing the session token
     * @return true if the cookie was successfully found and removed, false otherwise
     */
    public boolean deleteCookie(String cookie) {
        String cookieValue = CookieService.getInstance().getCookieValue(cookie, "habitrabbit");
        return activeCookies.remove(cookieValue)!=null;
    }

    /**
     * Validates a cookie and retrieves the associated user ID if the session is active.
     *
     * @param cookie the raw cookie header string to validate
     * @return the userId associated with the cookie, or -1L if the cookie is invalid or inactive
     */
    public Long getUserIdIfActive(String cookie) {
        String c = getCookieValue(cookie, "habitrabbit");
        return activeCookies.getOrDefault(c, -1L);
    }

    /**
     * Constructs a standard Set-Cookie header string with security attributes.
     *
     * @param cookie   the session token value
     * @param path     the URL path for which the cookie is valid
     * @param httpOnly whether the cookie should be inaccessible to client-side scripts
     * @return a formatted HTTP cookie string
     */
    public String getCookieConfiguration(String cookie, String path, boolean httpOnly) {
        return String.format("habitrabbit=%s; Path=%s; %s; Max-Age=3600; SameSite=Strict",
                cookie, path, httpOnly ? "HttpOnly; " : "");
    }

    /**
     * Parses a specific cookie value from a standard HTTP Cookie header string.
     *
     * @param cookieHeader the full Cookie header string from the request
     * @param cookieName   the name of the specific cookie to retrieve
     * @return the value of the cookie if found, or null if the header is empty or the name is missing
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
