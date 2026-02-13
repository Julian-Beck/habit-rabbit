# 🐰 HabitRabbit - Gamified Habit Tracker

HabitRabbit ist eine Fullstack-Webanwendung, die Benutzern hilft, gesunde Gewohnheiten aufzubauen und beizubehalten. Durch den Einsatz von Gamification-Elementen werden Fortschritte belohnt, indem neue "Rabbits" freigeschaltet werden, während Streaks die tägliche Disziplin fördern.



---

## 🚀 Features

* **Gewohnheitsmanagement:** Erstellen, Kategorisieren und Verwalten von täglichen oder wöchentlichen Habits.
* **Gamification:** Ein Level-System, das basierend auf der Anzahl der erledigten Habits verschiedene Hasen-Belohnungen freischaltet.
* **Streak-System:** Visualisierung der täglichen Login-Kontinuität ("Hot Streaks").
* **Kategorisierung:** Organisation von Habits in benutzerdefinierten Kategorien für bessere Übersicht.

---

## 🛠 Technische Architektur

Das Projekt folgt einer sauberen Trennung von Frontend und Backend (Decoupled Architecture).

### Backend (Spring Boot)
* **Framework:** Spring Boot 3.x
* **Datenbank:** JPA
* **Architektur:** Layered Architecture (Controller -> Service -> Repository -> Entity) mit DTO-Mapping.
* **Design Patterns:** Einsatz des **Strategy Patterns** für flexible Habit-Frequenz-Logik.



### Frontend (React)
* **Library:** React 18
* **Routing:** React Router 6
* **State Management:** Hooks (`useState`, `useEffect`, `useMemo`, `useCallback`) und Custom Hooks für die Gamification-Logik.
* **Styling:** Modularer CSS-Ansatz.

---

## 📦 Installation & Setup

### Voraussetzungen
* Java 17 oder höher
* Node.js & npm
* Maven

### Backend starten
1. Navigiere in den Ordner `backend`.
2. Erstelle eine `application.properties` (falls nicht vorhanden).
3. Starte die Anwendung:
   ```bash
   mvn spring-boot:run

### Frontend starten
1. Navigiere in den Ordner `frontend`.
2. Installiere die Abhängigkeiten
   ```
   npm install
   
3. Erstelle eine `.env` Datei mit der Backend-URL:
    ```
    REACT_APP_BACKEND_URL=http://localhost:8080
   
4. Starte den Development-Server:
    ```
    npm start

---

## 📝 Dokumentation

Das Projekt ist umfassend dokumentiert:

- **Backend:** Javadoc für alle Klassen.
- **Frontend:** JSDoc für alle React-Komponenten.
- **API:** SpringDoc mittels Swagger-UI - REST-konforme Endpunkte für User, Habits und Tracking.
    ```
    http://localhost:8080/swagger-ui/index.html
- **[Projektdokumentation](docs/00-table-of-contents.md)**

---

## 👥 Mitwirkende

- Jana Heinrich
- Julian Beck
- Ronaldo Da Ros
- Harshenee Ganapandithan
- Emma Guinaudeau

---

