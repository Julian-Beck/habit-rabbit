import React, { useState } from "react";
import "./App.css";
import CreateHabitModal from "./CreateHabitModal";

import { getAllCategories, createCategory } from "./api/categories";

function CreateHabitButton() {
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
      // data ist vermutlich ein Array (kommt aus Set<CategoryEntity>)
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
        + Open Modal
      </button>

      {catLoading && <p style={{ marginTop: 8 }}>Lade Kategorien…</p>}
      {catError && <p style={{ marginTop: 8 }}>{catError}</p>}

      <CreateHabitModal
        isOpen={open}
        onClose={() => setOpen(false)}
        categories={categories}
        onSubmit={async ({ habitName, categoryId }) => {
          await createHabit({
            name: habitName,
            description: null,
            categoryId: Number(categoryId),
          });

          setOpen(false);

        }}

        onCreateCategory={async (categoryName) => {
          const created = await createCategory(categoryName);
          setCategories(prev => [...prev, created]);
          return created; // wichtig: Modal kann direkt auswählen
        }}


      />
    </div>
  );
}

export default CreateHabitButton;
