const API_BASE = `${process.env.REACT_APP_BACKEND_URL}/api`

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

    // 204 => kein Body
    if (res.status === 204) return null;

    // manchmal text/plain
    const contentType = res.headers.get("content-type") || "";
    if (!contentType.includes("application/json")) {
        return await res.text();
    }
    return await res.json();
}
