package org.example.habitrabbit.Services;

import org.apache.catalina.User;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.example.habitrabbit.Exceptions.UnauthorizedException;


public class CookieService {
    private static CookieService instance;
    private static HashMap<String, Long> activeCookies;
    private CookieService() {
        activeCookies = new HashMap<>();
    }
    public static CookieService getInstance() {
        if (instance == null) instance = new CookieService();
        return instance;
    }

    public String createCookie(Long userId) {
        String newCookie = UUID.randomUUID().toString();
        activeCookies.put(newCookie, userId);
        return newCookie;
    }

    public boolean deleteCookie(String cookie) {
        String cookieValue = CookieService.getInstance().getCookieValue(cookie, "habitrabbit");
        return activeCookies.remove(cookieValue)!=null;
    }

    public Long getUserIdIfActive(String cookieHeader) {
        String c = getCookieValue(cookieHeader, "habitrabbit");
        if (c == null) return null;
        return activeCookies.get(c); // null wenn nicht aktiv
    }

    public long requireUserId(String cookieHeader) {
        Long userId = getUserIdIfActive(cookieHeader);
        if (userId == null || userId <= 0) {
            throw new UnauthorizedException("Session invalid or missing.");
        }
        return userId;
    }

    public String getCookieConfiguration(String cookie, String path, boolean httpOnly) {
        return String.format("habitrabbit=%s; Path=%s; %s; Max-Age=3600; SameSite=Strict",
                cookie, path, httpOnly ? "HttpOnly; " : "");
    }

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
