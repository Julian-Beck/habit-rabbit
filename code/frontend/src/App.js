import React, { useState } from "react";
import logo from "./logo.svg";
import "./App.css";
import LoginForm from "./LoginForm";
import CreateHabitModal from "./CreateHabitModal";

import { getAllCategories, createCategory } from "./api/category";

function App() {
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
    <div className="App">
      <header className="App-header">
        <img src={logo} className="App-logo" alt="logo" />

        <LoginForm />

        <button onClick={openModalAndLoadCategories} style={{ marginTop: 16 }}>
          + Open Modal
        </button>

        {catLoading && <p style={{ marginTop: 8 }}>Lade Kategorien…</p>}
        {catError && <p style={{ marginTop: 8 }}>{catError}</p>}
      </header>

      <CreateHabitModal
        isOpen={open}
        onClose={() => setOpen(false)}
        categories={categories}
        onSubmit={({ habitName, categoryId }) => {
          console.log("Create Habit:", habitName, categoryId);
          setOpen(false);
        }}
        onCreateCategory={async (categoryName) => {
          const newCat = { id: Date.now(), name: categoryName };
          setCategories((prev) => [...prev, newCat]);
          return newCat;
        }}

      />
    </div>
  );
}

export default App;
