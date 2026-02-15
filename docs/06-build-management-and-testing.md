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


### Unit-Tests
In den Endpoint-Tests werden die Methoden der Controller-Klassen über ihre Endpoints getestet.

### Integrationstests
Hier werden die Zugriffe der Logik-Schicht (Services) über die Repositories auf die Datenbank getestet.
