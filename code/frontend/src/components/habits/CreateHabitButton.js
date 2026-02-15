import React, { useState } from "react";
import "../../styles/App.css";
import "../../styles/index.css"
import HabitModal from "./HabitModal";

import { getAllCategories, createCategory } from "../../services/categories";
import {createHabit} from "../../services/habits";

/**
 * Renders a button that opens the {@link HabitModal} for creating a new habit.
 *
 * <p>
 * When the button is clicked, the component opens the modal and loads the user's categories
 * via the backend API. It also wires the modal callbacks to create habits and categories.
 * </p>
 *
 * @component
 * @param {Object} props
 * Component properties.
 *
 * @param {function(): (void|Promise<void>)} [props.onHabitCreated]
 * Optional callback invoked after a habit was successfully created.
 * Typically used to refresh the habit list in the parent component.
 *
 * @returns {JSX.Element}
 * The rendered CreateHabitButton component.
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
