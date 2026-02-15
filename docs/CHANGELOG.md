# Changelog

Alle relevanten Änderungen an diesem Projekt werden in dieser Datei dokumentiert.

Das Format basiert auf dem Prinzip von "Keep a Changelog"
und verwendet semantische Versionierung (SemVer).

## [v1.0.0] - Final Release

### Added
- Letzte Backend-Integrationstests
- Letzte Unit-Tests für Services und Controller
- Abschlussdokumentation inkl. aller Anforderungen

### Changed
- Code-Struktur in Backend und Frontend final bereinigt


### KnowIssues
- delete löscht HabitZeile nicht im Frontend (seit letztem Merge :/)


### Fixed
- letzten kleinen Bugs gefixt

### Tested
- Alle Unit-Tests erfolgreich ausgeführt
- Alle Integrationstests erfolgreich bestanden
- CI-Pipeline läuft vollständig ohne Fehler

---

## [v0.8.0] - Backend Testing, Stability and Documentation

### Added
- TrackerIntegrationTests
- CategoryIntegrationTests
- Erweiterte HabitIntegrationTests
- Tracker Service Unit Tests
- Zusätzliche JUnit Tests für Backend-Services
- GitLab CI Dokumentation
- Docker Usage Dokumentation
- CI/CD Dependency Dokumentation


### Changed
- Integration Tests für Tracker, User, Category und Habit überarbeitet
- 404-Handling optimiert
- CI/CD Pipeline verbessert
- Javadoc erweitert und verbessert

### Fixed
- Löschen eines bereits als „done“ markierten Habits (#51)
- Account-Löschproblem behoben (#52)
- ProgressAnzeige fix (#53)
- Integration Tests stabilisiert
- Artefakt-Pfade i- CI/CD fix

---

## [v0.7.0] - Exception Handling & Documentation Enhancement
13-02-2026

### Added
- Projekt-Dokumentation v1 (README, End-User-Dokumentation)
- Erweiterte Javadoc für Backend-Komponenten
- JSDoc im gesamten Frontend
- Einführung einer AppException-Hierarchie
- Logging in Backend-Endpunkten

### Changed
- Exception-Konzept überarbeitet und vereinheitlicht
- Einheitliches BadRequest-Handling in allen Endpoints implementiert

### Fixed
- Import-Probleme im Backend behoben

---

## [v0.6.0] - Deployment & Documentation Integration
09-02-2026

### Added
- CI/CD integriert und verbessert
- Docker Setup für Backend
- Swagger UI (API-Dokumentation)
- DemoDataExecutor for DemoData
- Javadoc für Controller, Entities, DTOs, Repositories und Strategies
- Zentrale getUser API im Frontend
- Filter- und Sortierfunktion im Frontend
- Tests erstellt UserService, Habit- und UserEntity

### Changed
- Layout und CSS überarbeitet
- Backend-Integration zwischen Frontend und Habit/Category Logik angepasst

### Fixed
- Anzeigeproblem von CurrentRabbit
- Unmerged Dateien (DS_Store)
- Kleinere Backend- und Integrationsfehler

---

## [v0.5.0] - Frontend ready to use & Backend refinement
25-01-2026

### Added
- Register Page with User Registration
- User Streak inkl. Logik im Backend
- Create Habit Pop-Up
- Profile UI Delete Button
- Habit Rewards
- Filter- und Sortierfunktion
- ProgressBar, CurrentRabbit und StreakUI
- TrackerEntity mit Strategy Pattern
- Streak-Logik im Backend


### Changed
- Layout und CSS überarbeitet
- Category- und Habit-Logik stabilisiert
- Statuscodes & Cookie-Handling verbessert

### Fixed
- Habitklassen verbessert
- TrackerController Fehler
- Merge-Konflikte & kleinere Bugs

---

## [0.4.0] - Frontend Set-up + First Frontend Page
10-12-2025

### Added
- Frontend Projekt initialisiert (REACT)
- Erste Frontend-Seitenstruktur
- Login-Prototyp und API-Anbindung (erste Version)
- Basisfunktionen für Habits im Frontend (Create/Delete/Show)

### Fixed
- Category verbessert
- Cookie-Funktionalität im Frontend stabilisiert

---

## [0.3.0] - CRUD Operations
26-11-2025

### Added
- CRUD-Funktionalität für Habit und Category (Create/Delete/Update/Get, soweit umgesetzt)
- Tracker-Funktionalitäten (Done/Undone + Counting Methoden)
- GetAllHabits / GetAllCategories im User-Kontext

### Fixed
- Merge-Konflikte und fehlerhafte Zustände nach Merges bereinigt
- Bugs in Endpoints (User/Habit/Category) behoben

### Changed
- DTOs/Entities/Repositories angepasst (HabitDTO/HabitEntity/HabitRepository/UserService/UserController)
- Category- Implementation verbessert

---

## [0.2.0] - Auth & Core Backend
15-11-2025

### Added
- User Registration/Login/Logout (Cookie-basierte Lösung)
- Basis-Security-Konfiguration
- TrackerController + erste Tracker-Service Logik
- User-Habit Relation

### Changed
- Ordner-Struktur und Security erweitert

---

## [0.1.0] -Backend Grundstruktur - 
04-11-2025


### Added
- Initiales Spring Boot Projekt
- Backend-Struktur mit ersten Klassen
- Erste Endpoints (create/getHabit)
- Bruno zum API testen