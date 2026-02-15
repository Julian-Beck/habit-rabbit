import React, { useState } from "react";
import "../../styles/App.css";
import "../../styles/index.css"
import HabitModal from "./HabitModal";

import { getAllCategories, createCategory } from "../../services/categories";
import {createHabit} from "../../services/habits";

/**
 * A component that renders a button to trigger the creation of a new habit.
 * It manages the state for the HabitModal, handles category fetching,
 * and orchestrates the API calls for creating habits and categories.
 * @component
 * @param {Object} props - Component properties.
 * @param {Function} [props.onHabitCreated] - Callback function triggered after a habit is successfully created to refresh the UI.
 * @returns {JSX.Element} The CreateHabitButton component.
 */
function CreateHabitButton({ onHabitCreated }) {
  const [open, setOpen] = useState(false);
  const [categories, setCategories] = useState([]);
  const [catLoading, setCatLoading] = useState(false);
  const [catError, setCatError] = useState("");
  const openModalAndLoadCategories = async () => {
    setOpen(true);
    setCatError("");

    try {
      setCatLoading(true);
      const data = await getAllCategories();
      setCategories(Array.isArray(data) ? data : []);
    } catch (e) {
      setCatError(e.message || "Category not found");
      setCategories([]);
    } finally {
      setCatLoading(false);
    }
  };

  return (
    <div>
      <button className="button-19-small button-new-habit" onClick={openModalAndLoadCategories}>
        + New Habit
      </button>
      {catLoading && <p style={{ marginTop: 8 }}>Loading Categories…</p>}
      {catError && <p style={{ marginTop: 8 }}>{catError}</p>}
      <HabitModal
          isOpen={open}
          onClose={() => setOpen(false)}
          categories={categories}
          onSubmit={async ({ habitName, categoryId, frequency }) => {
              console.log("SUBMIT frequency:", frequency);

              await createHabit({
                  name: habitName,
                  description: null,
                  categoryId: Number(categoryId),
                  frequency,
              });

              setOpen(false);
              onHabitCreated?.();
          }}

          onCreateCategory={async (categoryName) => {
            const created = await createCategory(categoryName);
            setCategories((prev) => [...prev, created]);
            return created;
          }}
      />
    </div>
  );
}

export default CreateHabitButton;
