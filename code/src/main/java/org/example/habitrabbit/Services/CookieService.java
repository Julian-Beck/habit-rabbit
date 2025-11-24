package org.example.habitrabbit.Services;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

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
        return activeCookies.remove(cookie)!=null;
    }

    public boolean isCookieActive(String newCookie) {
        return activeCookies.containsKey(newCookie);
    }

    public Long getUserIdFromCookie(String cookie) {
        return activeCookies.get(cookie);
    }

}
