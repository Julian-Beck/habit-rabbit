## Projekt-Dokumentation
# HabitRabbit
**Modul:** Software-Entwicklung 3

## Projektentwickler
- Jana Heinrich (Matr.Nr.: )
- Julian Beck (Matr.Nr.: )
- Ronaldo Da Ros (Matr.Nr.: )
- Harshenee Gnanapandithan (Matr.Nr.: )
- Emma Guinaudeau (Matr.Nr.: )
---
## Inhaltsverzeichnis

## 1. Projektbeschreibung
1. Vision von HabitRabbit
1. Kernfunktionalitäten

## 2. Klassendiagramm
1. Visualisierung der Datenstruktur.
1. Erläuterung der Entitäten und deren Relationen.

## 3. Architekturmuster
1. Frontend Muster:** (z.B. MVVM oder Component-based Architektur).
1. Backend Muster:** (z.B. Layered Architecture / Controller-Service-Repository).

## 4. Kommunikation der Komponenten
1. Wie Frontend und Backend kommunizieren (RESTful API, JSON).

## 5. SOLID-Prinzip
1. Definition der SOLID-Prinzipien.
1. Konkrete Anwendungsbeispiele innerhalb unseres Codes.

## 6. Git-Nutzung
1. Commit Struktur (z.B. Conventional Commits).
1. Branch Struktur (z.B. Feature-Branch-Workflow).
1. Milestones (Projektphasen und Deadlines).
1. Issues mit Labels (Organisation von Bugs und Features).
1. Tags und Changelog (Versionierung und Dokumentation der Releases).

## 7. Schnittstellen
* **8.1** API-Erstellung und Dokumentation mit Swagger.
* **8.2** Entscheidungshilfe: Warum asynchrone oder synchrone Kommunikation?
* **8.3 JPA Repository**
    * **8.3.1** Was es ist (Abstraktionsschicht für Datenbankzugriffe).
    * **8.3.2** Funktionsweise und Implementierung im Projekt.

## 8. Build-Management
* **9.1** Docker-Nutzung und welche Infrastrukturkomponenten dadurch ersetzt werden.

## 9. Testing
* **10.1** Unit-Tests (Logikprüfung einzelner Klassen).
* **10.2** Integrationstests (Zusammenspiel der Komponenten).

## 10. CI/CD Optionen
* **11.1** Definition der Pipelines (z.B. Build -> Test -> Deploy).
* **11.2** Begründung der gewählten Tools und Workflows.

## 11. KI-Nutzung

## 12. Reflexion
1. Jana Heinrich
1. Julian Beck
1. Ronaldo Da Ros
1. Harshenee Gnanapandithan
1. Emma Guinaudeau

---
## 1. Projektbeschreibung
1. **Vision von HabitRabbit**

HabitRabbit ist eine innovative Habit-Tracking-App, die darauf abzielt, die persönliche Zielsetzung aus der Zone der Disziplin in die Zone des Spielspaßes zu heben. Viele Menschen scheitern an der Etablierung neuer Gewohnheiten, weil die unmittelbare Belohnung fehlt. 

HabitRabbit schließt diese Lücke durch ein motivierendes Gamification-System: Jede erledigte Aufgabe bringt den Nutzer nicht nur seinen Zielen näher, sondern füttert auch seinen digitalen Fortschritt.
1. **Kernfunktionalitäten**

Folgend werden die verschiedenen Kernfunktionalitäten der HabitRabbit Applikation beschrieben und zeigen somit die Umsetzung der zuvor genannten Vision.
- Nutzer können sich ein eigenes HabitRabbit-Profil erstellen, indem sie sich Registrieren und sich schließlich mit diesem Account Anmelden.
- Der Nutzer ist nachfolgend in der Lage seinen Usernamen oder das Passwort zu ändern, sich auszuloggen und den Account zu löschen.
- Die Hauptfunktion der Anwendung ist das Erstellen der Habits. Das Habit wird definiert durch den eigentlichen Namen, einer Kategorie die vom Nutzer selbst erstellt und zugewiesen wird, einer Regelmäßigkeit ()
---