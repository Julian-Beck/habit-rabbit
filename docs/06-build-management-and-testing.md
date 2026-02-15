# 06 Build Management and Testing
### Maven
Zur Entwicklung des Backends wurde mit Java Spring Boot und für das Build- und Dependency-Management wird Maven genutzt.  

### Node
Das Frontend ist mit React entwickelt und wird über `Create React App` (Node.js-basiertes Build-Tooling) gebündelt.
Der Befehl zum Builden des React Projektes ist:
```
npm build
```
oder zum Ausführen inklusive Buildung:
```
npm start
```

### Docker
#### Images
Für das Backend und das Frontend existiert jeweils ein eigenes Dockerfile, mit dem aus dem Quellcode Container-Images erzeugt werden.

- Backend Base-Image: `maven:3.9-amazoncorretto-21`
- Frontend Base-Image: `node:18-alpine`

Die Images können ausgeführt werden mit:
- Backend: `docker run --network host habit-rabbit-backend`
- Frontend: `docker run --network host habit-rabbit-frontend`

#### Compose
Die Datei `docker-compose.yml` befindet sich im Projektstamm. Mit folgendem Befehl können beide Container-Images gleichzeitig gestartet werden:

```
docker compose up
```

Docker Compose baut bei Bedarf die benötigten Images (falls noch nicht vorhanden) und startet die konfigurierten Services in einem gemeinsamen Bridge-Netzwerk. Alternativ können die Images vorab gebaut werden:

```
docker compose build #oder
docker compose up --build
```

Zum Herunterfahren nutzt man diesen Befehl:
```
docker compose down
```

### Unit-Tests
In den Endpoint-Tests werden die Methoden der Controller-Klassen über ihre Endpoints getestet.

### Integrationstests
Hier werden die Zugriffe der Logik-Schicht (Services) über die Repositories auf die Datenbank getestet.
