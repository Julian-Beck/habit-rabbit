import { apiFetch } from "./client";

/**
 * API service for category-related operations.
 * These functions interact with the backend category endpoints.
 */

/**
 * Fetches all categories associated with the currently authenticated user.
 * @returns {Promise<Array>} A promise that resolves to an array of category objects.
 */
export function getAllCategories() {
  return apiFetch("/category/all");
}

/**
 * Creates a new category for the user.
 * @param {string} name - The name of the new category to be created.
 * @returns {Promise<Object>} A promise that resolves to the created category entity.
 */
export function createCategory(name) {
  return apiFetch("/category/create", {
    method: "POST",
    body: JSON.stringify({ name }),
  });
}

/**
 * Updates the name of an existing category.
 * @param {number|string} categoryId - The unique identifier of the category to update.
 * @param {string} name - The new name to be assigned to the category.
 * @returns {Promise<Object>} A promise that resolves to the updated category entity.
 */
// optional (später fürs Bearbeiten):
export function updateCategory(categoryId, name) {
  return apiFetch(`/category/update/${categoryId}`, {
    method: "PUT",
    body: JSON.stringify({ name }),
  });
}

/**
 * Deletes a specific category by its ID.
 * @param {number|string} categoryId - The unique identifier of the category to be removed.
 * @returns {Promise<void>} A promise that resolves when the deletion is successful.
 */
export function deleteCategory(categoryId) {
  return apiFetch(`/category/${categoryId}`, { method: "DELETE" });
}
