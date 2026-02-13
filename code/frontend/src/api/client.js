/**
 * Base URL for the backend API, retrieved from environment variables.
 * @constant {string}
 */
const API_BASE = `${process.env.REACT_APP_BACKEND_URL}/api`

/**
 * A wrapper around the native Fetch API to handle boilerplate tasks for the HabitRabbit backend.
 * * Features:
 * - Automatically prepends the API base URL.
 * - Sets 'credentials: include' to ensure session cookies are sent with requests.
 * - Sets default 'Content-Type: application/json' headers.
 * - Handles HTTP errors by throwing an Exception with the response text.
 * - Parses JSON automatically, but falls back to plain text if the content type differs.
 * - Handles HTTP 204 (No Content) by returning null.
 *
 * @async
 * @param {string} path - The API endpoint path (e.g., "/category/all").
 * @param {Object} [options={}] - Additional fetch options (method, headers, body, etc.).
 * @throws {Error} Throws an error if the response status is not 'ok' (2xx).
 * @returns {Promise<any>} A promise that resolves to the parsed JSON body, plain text, or null.
 */
export async function apiFetch(path, options = {}) {
    const res = await fetch(`${API_BASE}${path}`, {
        credentials: "include",
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {}),
        },
        ...options,
    });

    if (!res.ok) {
        const text = await res.text().catch(() => "");
        const msg = text || `HTTP ${res.status}`;
        throw new Error(msg);
    }

    // 204 => no Body
    if (res.status === 204) return null;

    const contentType = res.headers.get("content-type") || "";
    if (!contentType.includes("application/json")) {
        return await res.text();
    }
    return await res.json();
}
