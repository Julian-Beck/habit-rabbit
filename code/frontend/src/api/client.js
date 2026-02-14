// src/api/client.js

const API_BASE = `${process.env.REACT_APP_BACKEND_URL}/api`;

export class ApiError extends Error {
    constructor(message, { status, path, fieldErrors, raw } = {}) {
        super(message);
        this.name = "ApiError";
        this.status = status;
        this.path = path;
        this.fieldErrors = fieldErrors;
        this.raw = raw; // original response body (string or object)
    }
}

export async function apiFetch(path, options = {}) {
    // Only set Content-Type when we actually send a body
    const headers = {
        ...(options.headers || {}),
    };
    if (options.body && !headers["Content-Type"]) {
        headers["Content-Type"] = "application/json";
    }

    const res = await fetch(`${API_BASE}${path}`, {
        credentials: "include",
        headers,
        ...options,
    });

    // 204 => no body
    if (res.status === 204) return null;

    const contentType = res.headers.get("content-type") || "";
    const isJson = contentType.includes("application/json");

    let body;
    if (isJson) {
        body = await res.json().catch(() => null);
    } else {
        body = await res.text().catch(() => "");
    }

    if (!res.ok) {
        // Backend ApiError shape: { status, error, message, path, fieldErrors? }
        if (body && typeof body === "object") {
            throw new ApiError(body.message || body.error || `HTTP ${res.status}`, {
                status: body.status ?? res.status,
                path: body.path,
                fieldErrors: body.fieldErrors,
                raw: body,
            });
        }

        const msg =
            typeof body === "string" && body.trim() ? body : `HTTP ${res.status}`;

        throw new ApiError(msg, { status: res.status, raw: body });
    }

    return body;
}
