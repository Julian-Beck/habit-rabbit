import React, { useEffect, useMemo, useState } from "react";

/**
 * A modal component for creating new habits and managing categories.
 * * This component provides a multi-step form experience where users can:
 * - Enter a habit name.
 * - Select an existing category or create a new one on the fly.
 * - Define the tracking frequency (Daily/Weekly).
 * - Automatic alphabetization of categories and state cleanup on close.
 * * @component
 * @param {Object} props - Component properties.
 * @param {boolean} props.isOpen - Controls whether the modal is visible.
 * @param {Function} props.onClose - Callback to close the modal.
 * @param {Array<Object>} [props.categories=[]] - List of available category objects ({id, name}).
 * @param {Function} props.onSubmit - Callback function triggered when the form is submitted.
 * @param {Function} props.onCreateCategory - Async callback to handle the creation of a new category.
 * @returns {JSX.Element|null} The rendered modal or null if not open.
 */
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
      frequency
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
      <div style={styles.backdrop} onMouseDown={onClose}>
        <div style={styles.modal} onMouseDown={(e) => e.stopPropagation()}>
          <div style={styles.header}>
            <h2 style={{ margin: 0 }}>Create Habit</h2>
            <button style={styles.iconBtn} onClick={onClose} aria-label="Close">
              ✕
            </button>
          </div>

          <div style={styles.body}>
            <label style={styles.label}>Habit Name</label>
            <input
                style={styles.input}
                value={habitName}
                onChange={(e) => setHabitName(e.target.value)}
                placeholder="z. B. an SE3 Projekt arbeiten"
            />

            <div style={{ height: 12 }} />

            <div style={styles.row}>
              <div style={{ flex: 1 }}>
                <label style={styles.label}>Category</label>
                <select
                    style={styles.select}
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
                  style={{ ...styles.secondaryBtn, marginTop: 22 }}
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
                <div style={styles.subBox}>
                  <label style={styles.label}>New Category Name</label>
                  <input
                      style={styles.input}
                      value={newCategoryName}
                      onChange={(e) => setNewCategoryName(e.target.value)}
                      placeholder="z. B. Studium"
                  />

                  <div style={styles.rowRight}>
                    <button
                        style={styles.secondaryBtn}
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
                        style={styles.primaryBtn}
                        onClick={handleCreateCategory}
                        type="button"
                    >
                      Create
                    </button>
                  </div>
                </div>
            )}

            <div style={{ height: 12 }} />

            <label style={styles.label}>Frequency</label>
            <select
                style={styles.select}
                value={frequency}
                onChange={(e) => setFrequency(e.target.value)}
            >
              <option value="DAILY">Daily</option>
              <option value="WEEKLY">Weekly</option>
            </select>


            {error && <div style={styles.error}>{error}</div>}
          </div>

          <div style={styles.footer}>
            <button style={styles.secondaryBtn} onClick={onClose} type="button">
              Close
            </button>
            <button style={styles.primaryBtn} onClick={handleSubmit} type="button">
              Create Habit
            </button>
          </div>
        </div>
      </div>
  );
}

const styles = {
  backdrop: {
    position: "fixed",
    inset: 0,
    background: "rgba(0,0,0,0.45)",
    display: "flex",
    alignItems: "center",
    justifyContent: "center",
    padding: 16,
    zIndex: 1000,
  },
  modal: {
    width: "100%",
    maxWidth: 560,
    background: "#111827",
    color: "#E5E7EB",
    border: "1px solid rgba(255,255,255,0.1)",
    borderRadius: 12,
    boxShadow: "0 20px 60px rgba(0,0,0,0.45)",
    overflow: "hidden",
  },
  header: {
    display: "flex",
    alignItems: "center",
    justifyContent: "space-between",
    padding: "14px 16px",
    borderBottom: "1px solid rgba(255,255,255,0.08)",
  },
  body: { padding: 16 },
  footer: {
    padding: 16,
    borderTop: "1px solid rgba(255,255,255,0.08)",
    display: "flex",
    justifyContent: "flex-end",
    gap: 10,
  },
  label: {
    display: "block",
    fontSize: 12,
    opacity: 0.85,
    marginBottom: 6,
  },
  input: {
    width: "100%",
    padding: "10px 12px",
    borderRadius: 10,
    border: "1px solid rgba(255,255,255,0.12)",
    background: "#0B1220",
    color: "#E5E7EB",
    outline: "none",
  },
  select: {
    width: "100%",
    padding: "10px 12px",
    borderRadius: 10,
    border: "1px solid rgba(255,255,255,0.12)",
    background: "#0B1220",
    color: "#E5E7EB",
    outline: "none",
  },
  row: { display: "flex", gap: 10, alignItems: "flex-start" },
  rowRight: {
    display: "flex",
    justifyContent: "flex-end",
    gap: 10,
    marginTop: 10,
  },
  subBox: {
    marginTop: 12,
    padding: 12,
    borderRadius: 12,
    border: "1px solid rgba(255,255,255,0.1)",
    background: "rgba(255,255,255,0.03)",
  },
  primaryBtn: {
    padding: "10px 12px",
    borderRadius: 10,
    border: "1px solid rgba(255,255,255,0.15)",
    background: "#2563EB",
    color: "white",
    cursor: "pointer",
  },
  secondaryBtn: {
    padding: "10px 12px",
    borderRadius: 10,
    border: "1px solid rgba(255,255,255,0.15)",
    background: "rgba(255,255,255,0.06)",
    color: "#E5E7EB",
    cursor: "pointer",
  },
  iconBtn: {
    border: "none",
    background: "transparent",
    color: "#E5E7EB",
    cursor: "pointer",
    fontSize: 18,
    lineHeight: 1,
  },
  error: {
    marginTop: 12,
    padding: 10,
    borderRadius: 10,
    border: "1px solid rgba(239,68,68,0.35)",
    background: "rgba(239,68,68,0.12)",
    color: "#FCA5A5",
    fontSize: 13,
  },
};

