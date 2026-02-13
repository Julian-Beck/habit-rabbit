# 02 Known Issues
### Sicherheit

Wir haben bei dem Projekt wenig Wert auf den Sicherheits-Aspekt gelegt.

Dennoch haben wir bei dem User-Profil das Passwort mittels eines Hashs „versteckt“, damit diese nicht als Plaintext gespeichert werden.
Aktuell wird das Passwort im Backend allerdings noch im Plaintext verglichen, was ein Sicherheitsrisiko bietet.

Des Weiteren wird mittels der Cookie-Implementierung ein Session-Cookie, bei jedem Einloggen eines Users, erstellt,
hierbei dienen sie als Authentifizierung des Users, damit er sich nicht bei jedem Klick erneut "ausweisen" muss. 
Beim Ausloggen wird der Session-Cookie automatisch gelöscht.

Allerdings werden bisher keine inaktiven Cookies nach einer bestimmten Zeit gelöscht, dies kann noch verbessert werden.

### Komplexität

Die Implementierung des Trackers hat sich zu komplex und umständlich entwickelt, die extra Tracker-Tabelle wäre in diesem Maße nicht nötig gewesen.

Eine mögliche Lösung zur Vereinfachung wäre es den Eintrag der Erledigung eines Habits in die Habit-Tabelle direkt zu schreiben und nicht immer ein neues Tracker-Objekt zu erstellen. 

### UI

Das User Interface unserer Anwendung ist weder sicher, noch besonders user-freundlich gestaltet, auch hier ist viel Luft zu Verbesserung nach oben, durch beispielsweis:

- Klarere Design-Sprache
- Strukturierterer Aufbau
- Filtern von User-Eingaben (gegen beispielsweise XSS-Angriffe)

