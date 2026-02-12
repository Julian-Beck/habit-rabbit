package org.example.habitrabbit.Controllers;

import java.util.Map;

public record ApiError(String code, String message, Map<String, String> fieldErrors) {
    public static ApiError simple(String code, String message) {
        return new ApiError(code, message, Map.of());
    }
}

