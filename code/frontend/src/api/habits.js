import { apiFetch } from "./client";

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

export function getAllHabits() {
  return apiFetch("/habit/all");
}

export function getHabitsByCategory(categoryId) {
  return apiFetch(`/habit/all/by-category/${categoryId}`);
}

export function getHabitById(habitId) {
  return apiFetch(`/habit/${habitId}`);
}

export function deleteHabit(habitId) {
  return apiFetch(`/habit/${habitId}`, { method: "DELETE" });
}
