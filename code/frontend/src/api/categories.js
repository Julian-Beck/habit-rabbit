import { apiFetch } from "./client";

export function getAllCategories() {
  return apiFetch("/category/all");
}

export function createCategory(name) {
  return apiFetch("/category/create", {
    method: "POST",
    body: JSON.stringify({ name }),
  });
}

// optional (später fürs Bearbeiten):
export function updateCategory(categoryId, name) {
  return apiFetch(`/category/update/${categoryId}`, {
    method: "PUT",
    body: JSON.stringify({ name }),
  });
}

export function deleteCategory(categoryId) {
  return apiFetch(`/category/${categoryId}`, { method: "DELETE" });
}
