import { apiFetch } from "./client";

/**
 * Service for managing habits via the backend API.
 * Provides methods for creation, retrieval, and deletion of habit entities.
 */

/**
 * Creates a new habit for the authenticated user.
 * @param {Object} habitData - The habit details.
 * @param {string} habitData.name - The title of the habit.
 * @param {string} habitData.description - A short description of the habit.
 * @param {number|string} habitData.categoryId - The ID of the category this habit belongs to.
 * @param {string} habitData.frequency - The frequency (e.g., 'DAILY', 'WEEKLY').
 * @returns {Promise<Object>} A promise resolving to the created HabitEntity.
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
 * Retrieves all habits belonging to the current user.
 * @returns {Promise<Array>} A promise resolving to a list of HabitEntity objects.
 */
export function getAllHabits() {
  return apiFetch("/habit/all");
}

/**
 * Fetches all habits assigned to a specific category.
 * @param {number|string} categoryId - The unique identifier of the category.
 * @returns {Promise<Array>} A promise resolving to the filtered list of habits.
 */
export function getHabitsByCategory(categoryId) {
  return apiFetch(`/habit/all/by-category/${categoryId}`);
}

/**
 * Retrieves detailed information for a single habit.
 * @param {number|string} habitId - The unique identifier of the habit.
 * @returns {Promise<Object>} A promise resolving to the HabitEntity.
 */
export function getHabitById(habitId) {
  return apiFetch(`/habit/${habitId}`);
}

/**
 * Deletes a habit from the system.
 * @param {number|string} habitId - The ID of the habit to be removed.
 * @returns {Promise<void>} A promise that resolves when the habit is deleted.
 */
export function deleteHabit(habitId) {
  return apiFetch(`/habit/${habitId}`, { method: "DELETE" });
}
