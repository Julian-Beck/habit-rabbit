import React, { useEffect, useMemo, useState } from "react";
import "../../styles/HabitModal.css";

export default function HabitModal({
                                     isOpen,
                                     onClose,
                                     categories = [],
                                     onSubmit,
                                     onCreateCategory,
                                   }) {
  const [habitName, setHabitName] = useState("");
  const [categoryId, setCategoryId] = useState("");
  const [frequency, setFrequency] = useState("DAILY");

  const [showCreateCategory, setShowCreateCategory] = useState(false);
  const [newCategoryName, setNewCategoryName] = useState("");
  const [error, setError] = useState("");

  const sortedCategories = useMemo(() => {
    return [...categories].sort((a, b) =>
        (a?.name || "").localeCompare(b?.name || "")
    );
  }, [categories]);

  useEffect(() => {
    if (!isOpen) return;

    setHabitName("");
    setFrequency("DAILY");
    setShowCreateCategory(false);
    setNewCategoryName("");
    setError("");
    setCategoryId("");
  }, [isOpen]);

  useEffect(() => {
    if (!isOpen) return;

    if (!categoryId && sortedCategories.length > 0) {
      setCategoryId(sortedCategories[0].id?.toString?.() || "");
    }
  }, [isOpen, sortedCategories, categoryId]);

  if (!isOpen) return null;

  const handleSubmit = async () => {
    const name = habitName.trim();
    if (!name) {
      setError("Bitte einen Habit-Namen eingeben.");
      return;
    }
    if (!categoryId) {
      setError("Bitte eine Kategorie auswählen.");
      return;
    }

    setError("");
    await onSubmit?.({
      habitName: name,
      categoryId,
      frequency,
    });
  };

  const handleCreateCategory = async () => {
    const name = newCategoryName.trim();
    if (!name) {
      setError("Bitte einen Kategorienamen eingeben.");
      return;
    }

    setError("");

    try {
      const created = await onCreateCategory?.(name);
      setNewCategoryName("");
      setShowCreateCategory(false);

      if (created?.id != null) {
        setCategoryId(created.id.toString());
      }
    } catch (e) {
      setError("Kategorie konnte nicht erstellt werden.");
    }
  };

  return (
      <div className="habitModalBackdrop" onMouseDown={onClose}>
        <div className="habitModalModal" onMouseDown={(e) => e.stopPropagation()}>
          <div className="habitModalHeader">
            <h2 className="habitModalTitle">Create Habit</h2>
            <button className="habitModalIconBtn" onClick={onClose} aria-label="Close">
              ✕
            </button>
          </div>

          <div className="habitModalBody">
            <label className="habitModalLabel">Habit Name</label>
            <input
                className="habitModalInput"
                value={habitName}
                onChange={(e) => setHabitName(e.target.value)}
                placeholder="z. B. an SE3 Projekt arbeiten"
            />

            <div className="habitModalSpacer12" />

            <div className="habitModalRow">
              <div className="habitModalFlex1">
                <label className="habitModalLabel">Category</label>
                <select
                    className="habitModalSelect"
                    value={categoryId}
                    onChange={(e) => setCategoryId(e.target.value)}
                    disabled={sortedCategories.length === 0}
                >
                  {sortedCategories.length === 0 ? (
                      <option value="">Keine Kategorien vorhanden</option>
                  ) : (
                      sortedCategories.map((c) => (
                          <option key={c.id} value={String(c.id)}>
                            {c.name}
                          </option>
                      ))
                  )}
                </select>
              </div>

              <button
                  className={`habitModalSecondaryBtn habitModalCreateCategoryBtn`}
                  onClick={() => {
                    setShowCreateCategory((v) => !v);
                    setError("");
                  }}
                  type="button"
              >
                + Create Category
              </button>
            </div>

            {showCreateCategory && (
                <div className="habitModalSubBox">
                  <label className="habitModalLabel">New Category Name</label>
                  <input
                      className="habitModalInput"
                      value={newCategoryName}
                      onChange={(e) => setNewCategoryName(e.target.value)}
                      placeholder="z. B. Studium"
                  />

                  <div className="habitModalRowRight">
                    <button
                        className="habitModalSecondaryBtn"
                        onClick={() => {
                          setShowCreateCategory(false);
                          setNewCategoryName("");
                          setError("");
                        }}
                        type="button"
                    >
                      Cancel
                    </button>
                    <button
                        className="habitModalPrimaryBtn"
                        onClick={handleCreateCategory}
                        type="button"
                    >
                      Create
                    </button>
                  </div>
                </div>
            )}

            <div className="habitModalSpacer12" />

            <label className="habitModalLabel">Frequency</label>
            <select
                className="habitModalSelect"
                value={frequency}
                onChange={(e) => setFrequency(e.target.value)}
            >
              <option value="DAILY">Daily</option>
              <option value="WEEKLY">Weekly</option>
            </select>

            {error && <div className="habitModalError">{error}</div>}
          </div>

          <div className="habitModalFooter">
            <button className="habitModalSecondaryBtn" onClick={onClose} type="button">
              Close
            </button>
            <button className="habitModalPrimaryBtn" onClick={handleSubmit} type="button">
              Create Habit
            </button>
          </div>
        </div>
      </div>
  );
}

