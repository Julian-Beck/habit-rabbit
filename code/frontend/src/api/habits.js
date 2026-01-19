import { apiFetch } from "./client";

export function createHabit({ name, description, categoryId }) {
  return apiFetch("/habit/create", {
    method: "POST",
    body: JSON.stringify({ name, description, categoryId }),
  });
}

export function getAllHabits() {
  return apiFetch("/habit/all");
}

// passt zu deinem Controller: /all/by-category/{categoryId}
export function getHabitsByCategory(categoryId) {
  return apiFetch(`/habit/all/by-category/${categoryId}`);
}

export function getHabitById(habitId) {
  return apiFetch(`/habit/${habitId}`);
}

// DEIN BACKEND: @DeleteMapping("/{habitId}")
export function deleteHabit(habitId) {
  return apiFetch(`/habit/${habitId}`, { method: "DELETE" });
}
