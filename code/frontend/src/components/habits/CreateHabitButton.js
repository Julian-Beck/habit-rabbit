import React, { useState } from "react";
import "../../styles/App.css";
import HabitModal from "./HabitModal";

import { getAllCategories, createCategory } from "../../api/categories";
import {createHabit} from "../../api/habits";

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
      setCatError(e.message || "Kategorien konnten nicht geladen werden");
      setCategories([]);
    } finally {
      setCatLoading(false);
    }
  };

  return (
    <div>
      <button onClick={openModalAndLoadCategories} style={{ marginTop: 16 }}>
        + New Habit
      </button>
      {catLoading && <p style={{ marginTop: 8 }}>Lade Kategorien…</p>}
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
