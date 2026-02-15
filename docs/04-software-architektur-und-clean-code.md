# 04 Software Architektur und Clean Code

### Package Struktur
Package-Struktur ist vorhanden. Dokumentation dieser siehe ADR im Wiki mit der **ID 009**.

### Klassendiagramm
Das Frontend-Klassendiagramm ist im Git-Repo [hier](images/frontend-UML.drawio.png) abgelegt.
Das Backend-Klassendiagramm ist im Git-Repo [hier](images/Backend-UML.drawio.png) abgelegt.
### SOLID-Prinzipien
Die SOLID-Prinzipien werden in unserem Projekt angewandt.

Siehe beispielsweise:
- **Interfaces** wurden im Backend einmal für die Repositories verwendet, die das JPA-Repository erweitern und von den Services verwendet wurden, und zum Anderen für die Umsetzung der unterschiedlichen Frequencies der Habits. 
Dies erfüllt das Open-Closed Principle.
- Anwendung des Single Responsibility Principle ist durch die klare Trennung der einzelnen Verantwortungen (User, Habit, etc.) erkennbar.
- Die **Austauschbarkeit im Frontend** wird durch die Components gewährleistet, die in den Pages wiederverwendet werden können.

### Architekturmuster
In unserem Projekt lassen sich drei grundlegende Architekturmuster definieren:

- **Decoupled Architecture** (Entkoppelte Client-Server-Architektur):
Das Backend und Frontend sind voneinander unabhängig und kommunizieren über die REST-API.
Theoretisch könnte man so das Frontend durch eine Mobile App austauschen und das Backend würde unabhängig von der jeweiligen Frontend-Umsetzung funktionieren.
- **Layered Architecture** (Schichtenmodell) im Backend:
In unserem Backend wird die Logikschicht (Service-Klassen) von den Controllern (Endpunkte) und den Repositories (DB-Zugriff) unterschieden.
- **Container-Component-Pattern** im Frontend:
Die pages fungieren als Container, die die Components beeinhalten / verwenden, die Components sind somit projektweit wiederverwendbar.


### Dokumentation des Codes

Die Dokumentation des Codes wurde im Backend mittels **JavaDoc** und im Frontend mittels **JSDoc** umgesetzt.

Zur gezielten Verdeutlichung von Elementen / Aktionen haben wir mit Inlinekommentaren gearbeitet.
Hierzu haben wir uns aber keine zusätzlichen Vorschriften definiert.

### AI-Tools

Die Dokumentation der von uns eingesetzten AI-Tools finden Sie [hier.](./04-1-AI-tools)