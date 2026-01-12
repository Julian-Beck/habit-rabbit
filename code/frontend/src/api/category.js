const BASE_URL = "http://localhost:8080/api/category";

export async function getAllCategories() {
  const res = await fetch(`${BASE_URL}/all`, {
    method: "GET",
    credentials: "include", // Cookie mitschicken
  });

  if (!res.ok) {
    const text = await res.text().catch(() => "");
    throw new Error(`Kategorien laden fehlgeschlagen (${res.status}): ${text}`);
  }

  return await res.json();
}

export async function createCategory(name) {
  const res = await fetch(`${BASE_URL}/create`, {
    method: "POST",
    credentials: "include",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ name }),
  });

  if (!res.ok) {
    const text = await res.text().catch(() => "");
    throw new Error(`Kategorie erstellen fehlgeschlagen (${res.status}): ${text}`);
  }

  return await res.json();
}
