import { apiFetch } from "./client";

/**
 * Service for managing habits via the backend API.
 *
 * <p>
 * Wraps calls to the backend endpoint <code>/api/habit</code>.
 * All requests are authenticated via session cookies (handled in {@link apiFetch}).
 * </p>
 */

/**
 * Creates a new habit for the authenticated user.
 *
 * @param {Object} habitData
 * The habit creation payload.
 *
 * @param {string} habitData.name
 * Title of the habit (must not be blank).
 *
 * @param {string} [habitData.description]
 * Optional description of the habit.
 *
 * @param {number|string} habitData.categoryId
 * ID of the category the habit belongs to.
 *
 * @param {"DAILY"|"WEEKLY"} habitData.frequency
 * Frequency of the habit.
 *
 * @returns {Promise<Object>}
 * Resolves to the created HabitEntity returned by the backend.
 *
 * @throws {ApiError}
 * - 400 if validation fails
 * - 403 if the category does not belong to the user
 * - 404 if category or user does not exist
 * - 409 if a habit with the same name already exists
 */
export function createHabit({ name, description, categoryId, frequency }) {
  return apiFetch("/habit/create", {
    method: "POST",
    body: JSON.stringify({
      name,
      description,
      categoryId,
      frequency,
    }),
  });
}

/**
 * Retrieves all habits belonging to the authenticated user.
 *
 * <p>
 * Each returned habit may include a computed property
 * <code>doneForToday</code>, determined by the backend.
 * </p>
 *
 * @returns {Promise<Array<Object>>}
 * Resolves to a list of HabitEntity objects (possibly empty).
 *
 * @throws {ApiError}
 * - 401 if the session is invalid or missing
 */
export function getAllHabits() {
  return apiFetch("/habit/all");
}

/**
 * Retrieves all habits assigned to a specific category.
 *
 * @param {number|string} categoryId
 * ID of the category used for filtering.
 *
 * @returns {Promise<Array<Object>>}
 * Resolves to a list of habits within the category (possibly empty).
 *
 * @throws {ApiError}
 * - 400 if the categoryId is invalid
 * - 403 if the category is not owned by the user
 * - 404 if the category does not exist
 */
export function getHabitsByCategory(categoryId) {
  return apiFetch(`/habit/all/by-category/${categoryId}`);
}

/**
 * Retrieves detailed information for a single habit.
 *
 * @param {number|string} habitId
 * ID of the habit.
 *
 * @returns {Promise<Object>}
 * Resolves to the HabitEntity.
 *
 * @throws {ApiError}
 * - 400 if the habitId is invalid
 * - 404 if the habit does not exist
 * - 403 if the habit is not owned by the user
 */
export function getHabitById(habitId) {
  return apiFetch(`/habit/${habitId}`);
}

/**
 * Deletes a habit owned by the authenticated user.
 *
 * @param {number|string} habitId
 * ID of the habit to delete.
 *
 * @returns {Promise<void>}
 * Resolves when deletion succeeds (HTTP 204).
 *
 * @throws {ApiError}
 * - 400 if the habitId is invalid
 * - 404 if the habit does not exist
 * - 403 if the habit is not owned by the user
 */
export function deleteHabit(habitId) {
  return apiFetch(`/habit/${habitId}`, { method: "DELETE" });
}
