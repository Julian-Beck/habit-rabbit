import { apiFetch } from "./client";

/**
 * API service for category-related operations.
 *
 * <p>
 * Provides abstraction over backend category endpoints.
 * All functions rely on {@link apiFetch} for authenticated requests.
 * </p>
 *
 * <p>
 * Backend base path: <code>/api/category</code>
 * </p>
 */

/**
 * Fetches all categories associated with the currently authenticated user.
 *
 * @returns {Promise<Array<Object>>}
 * A promise resolving to an array of category objects.
 *
 * @throws {Error}
 * If the request fails (e.g., unauthorized or network error).
 */
export function getAllCategories() {
  return apiFetch("/category/all");
}

/**
 * Creates a new category for the authenticated user.
 *
 * @param {string} name
 * The name of the category to create.
 *
 * @returns {Promise<Object>}
 * A promise resolving to the created category entity returned by the backend.
 *
 * @throws {Error}
 * If validation fails (400), a conflict occurs (409),
 * or the user is unauthorized (401).
 */
export function createCategory(name) {
  return apiFetch("/category/create", {
    method: "POST",
    body: JSON.stringify({ name }),
  });
}

/**
 * Updates the name of an existing category.
 *
 * @param {number|string} categoryId
 * The unique identifier of the category to update.
 *
 * @param {string} name
 * The new name to assign to the category.
 *
 * @returns {Promise<Object>}
 * A promise resolving to the updated category entity.
 *
 * @throws {Error}
 * If validation fails (400), access is forbidden (403),
 * or the category does not exist (404).
 */
export function updateCategory(categoryId, name) {
  return apiFetch(`/category/update/${categoryId}`, {
    method: "PUT",
    body: JSON.stringify({ name }),
  });
}

/**
 * Deletes a specific category by its ID.
 *
 * @param {number|string} categoryId
 * The unique identifier of the category to delete.
 *
 * @returns {Promise<void>}
 * Resolves when the deletion succeeds.
 *
 * @throws {Error}
 * If the category does not exist (404),
 * access is forbidden (403),
 * or the user is unauthorized (401).
 */
export function deleteCategory(categoryId) {
  return apiFetch(`/category/${categoryId}`, { method: "DELETE" });
}
