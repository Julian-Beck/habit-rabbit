/**
 * Base URL for all backend API requests.
 *
 * <p>
 * Uses the environment variable {@code REACT_APP_BACKEND_URL} and appends {@code /api}.
 * Example: {@code https://example.com/api}
 * </p>
 *
 * @type {string}
 */
const API_BASE = `${process.env.REACT_APP_BACKEND_URL}/api`;

/**
 * Error type thrown by {@link apiFetch} for non-2xx HTTP responses.
 *
 * <p>
 * Wraps backend error payloads (e.g. from the REST error handler) and exposes
 * HTTP status, request path and optional field-level validation errors.
 * </p>
 */
export class ApiError extends Error {

    /**
     * Creates an {@link ApiError}.
     *
     * @param {string} message
     * Human-readable error message.
     *
     * @param {Object} [details]
     * Additional error details.
     *
     * @param {number} [details.status]
     * HTTP status code.
     *
     * @param {string} [details.path]
     * Backend path associated with the error (if provided by the server).
     *
     * @param {Object<string,string>} [details.fieldErrors]
     * Optional map of field -> validation message.
     *
     * @param {string|Object} [details.raw]
     * Raw response body (string or parsed object).
     */
    constructor(message, { status, path, fieldErrors, raw } = {}) {
        super(message);
        this.name = "ApiError";
        this.status = status;
        this.path = path;
        this.fieldErrors = fieldErrors;
        this.raw = raw; // original response body (string or object)
    }
}

/**
 * Performs a backend API request with consistent JSON handling and error mapping.
 *
 * <p>
 * Features:
 * <ul>
 *   <li>Automatically sets {@code Content-Type: application/json} when a body is present and no content-type is provided.</li>
 *   <li>Automatically JSON-stringifies plain object bodies (but not {@link FormData} or {@link Blob}).</li>
 *   <li>Sends cookies via {@code credentials: "include"} for session-based auth.</li>
 *   <li>Parses JSON responses when {@code content-type} indicates JSON; otherwise returns text.</li>
 *   <li>Returns {@code null} for {@code 204 No Content} responses.</li>
 *   <li>Throws {@link ApiError} for non-OK responses, including structured server error payloads.</li>
 * </ul>
 * </p>
 *
 * @param {string} path
 * API path relative to {@link API_BASE}, e.g. {@code "/category/all"}.
 *
 * @param {RequestInit} [options]
 * Fetch options (method, headers, body, etc.). If {@code options.body} is a plain object,
 * it will be stringified automatically.
 *
 * @returns {Promise<Object|string|null>}
 * Parsed JSON object (if response is JSON), plain text (if not JSON), or {@code null} for 204.
 *
 * @throws {ApiError}
 * If the response status is not OK (non-2xx). The error contains status and optional
 * {@code fieldErrors} when provided by the backend.
 */
export async function apiFetch(path, options = {}) {
    const headers = {
        ...(options.headers || {}),
    };

    const hasContentType = Object.keys(headers).some(
        (k) => k.toLowerCase() === "content-type"
    );
    if (options.body && !hasContentType) {
        headers["Content-Type"] = "application/json";
    }

    let bodyToSend = options.body;

    const isPlainObject =
        bodyToSend &&
        typeof bodyToSend === "object" &&
        !(bodyToSend instanceof FormData) &&
        !(bodyToSend instanceof Blob);

    if (isPlainObject) {
        bodyToSend = JSON.stringify(bodyToSend);
    }

    const res = await fetch(`${API_BASE}${path}`, {
        credentials: "include",
        headers,
        ...options,
        body: bodyToSend,
    });

    if (res.status === 204) return null;

    const contentType = res.headers.get("content-type") || "";
    const isJson = contentType.includes("json");

    let body;
    if (isJson) {
        body = await res.json().catch(() => null);
    } else {
        body = await res.text().catch(() => "");
    }

    if (!res.ok) {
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

