const BASE_URL = '/api/habit';

export async function createHabit({ name, description, categoryId }) {
  const body = { name, description, categoryId };
  const response = await fetch(`${BASE_URL}/create`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json', // JSON schicken
    },
    credentials: 'include', // Cookie (Session) mitschicken
    body: JSON.stringify(body), // JS-Objekt -> JSON-String
  });
  if (!response.ok) {
    throw new Error('Konnte Habit nicht erstellen');
  }

export async function deleteHabit(habitId) {
  const response = await fetch(`${BASE_URL}/delete/${habitId}`, {
    method: 'POST',
    credentials: 'include',
  });
  if (!response.ok) {
    throw new Error('Konnte Habit nicht löschen');
  }
  return await response.text(); // Backend gibt Text zurück
}

export async function getHabitById(habitId) {
  const response = await fetch(`${BASE_URL}/${habitId}`, {
    method: 'GET',
    credentials: 'include',
  });
  if (!response.ok) {
    throw new Error('Konnte Habit nicht laden');
  }
  return await response.json();
}

export async function getAllHabitsForUser() {
  const response = await fetch(`${BASE_URL}/all`, {
    method: 'GET',
    credentials: 'include',
  });
  if (!response.ok) {
      throw new Error('Konnte Habits nicht laden');
  }
  return await response.json();
}}