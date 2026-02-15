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

