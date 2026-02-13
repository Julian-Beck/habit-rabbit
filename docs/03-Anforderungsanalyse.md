# 03 Anforderungsanalyse

### Verantwortlichkeiten
Die **Organisation der Verantwortlichkeiten** und Aufgabenverteilung siehe ADR im Wiki mit der **ID 000**.
### Rudimentäre Anforderungen

**Nicht-Funktionale-Anforderungen**
- Browser-Kompatibilität
- Geringe Ladezeiten
- Verständliche Fehlermeldungen, z.B. bei falscher Passwort-Eingabe
- Einfache UI mit zu SE passendem Design Language, z.B. Typewriter-Typographie 

**Funktionale Anforderungen**
- Mehrere User müssen sich einen Account erstellen können
- Die verschiedenen User dürfen nicht die Habits (Daten) der anderen sehen oder manipulieren können.
- Umsetzung der Kernanforderungen, wie folgend beschrieben.
### Kernanforderungen
Vor Beginn der eigentlichen Entwicklungs-Phase hatten wir unseren Kernanforderungen definiert und diese in drei Kategorien wie folgt unterteilt:

**MUST:**
- [x] Registrierung
- [x] Login
- [x] Logout
- [x] Account löschen
- [x] Habit erstellen
- [x] Habit abhaken
- [x] Habit löschen
- [x] Level-Funktion mit Progressbar
- [x] Streaks für täglichen Login

**SHOULD:**
- [x] Category erstellen
- [x] Category Habit hinzufügen
- [x] Filterfunktion

**COULD:**
- [x] Belohnungssystem mit Sticker (Rabbits)

Alle genannten Funktionen sind in HabitRabbit implementiert.

### User Story
>**Szenario:** 
> Ein regelmäßiger HabitRabbit User erstellt ein neues Habit und definiert dessen Details, um sich eine neue Routine anzugewöhnen.

**User Journey**

- User loggt sich in sein Habit-Profil ein
- User navigiert zur Habit-Liste
- User klickt Button "new Habit"
- User gibt Titel, Kategorie und Regelmäßigkeit ein und bestätigt die Erstellung
- Habit wird in der Liste angezeigt

### Scribbles / Entwurf

Unser [Entwurf](./diagrams/HabitRabbit_Entwurf.pdf) des UIDs ist im Git-Repo abgelegt.