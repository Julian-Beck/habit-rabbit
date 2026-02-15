# 08 Wahlthemen

### Schnittstellen
#### Richtung Client: Asynchrone API-Kommunikation

Obwohl der HTTP-Request auf der untersten Ebene ein "Request-Response"-Paar ist, ist die API aus Sicht des Clients asynchron.

**Warum?** Der Client sendet eine Anfrage an das Backend (z. B. /api/habits/all) und "wartet" nicht blockierend auf die Antwort. Der Browser-Thread bleibt frei, sodass die Benutzeroberfläche nicht einfriert.

Es wird das REST-Prinzip über HTTP genutzt. Da Netzwerkverzögerungen und Server-Rechenzeiten variieren, ist eine synchrone Kopplung (bei der das Programm während des Wartens anhält) in modernen Web-Apps nicht mehr vertretbar.

#### Synchronität im Backend

Wir haben uns für ein synchrones Backend entschieden, weil der Code dadurch viel einfacher zu schreiben und zu verstehen ist. 
Man kann Fehler leichter finden, weil alles logisch nacheinander abläuft und wir haben keine Probleme mit der Datenbank, da die Transaktionen immer sicher in einem Rutsch durchlaufen. 
Für unsere App reicht das völlig aus und spart uns unnötig komplizierte Logik.

#### Endpoint-Dokumentation
Sie finden die Endpoint-Dokumentation, nach Starten des Backends, unter dieser URL:
    
    http://localhost:8080/swagger-ui/index.html

### Persistenz
Da wir Spring Boot für unsere Projekt verwendet haben konnten wir auf selbst definierte Datenbankabfragen verzichten und das JPA-Repository dafür verwenden.

Normalerweise muss man in Java den einen EntityManager nutzen, um Transaktionen zu starten, Datenbankabfragen zu schreiben und Ergebnisse in Objekte zu mappen.

Das JPA Repository setzt sich als Abstraktionsschicht oben drauf. Man definiert nur ein Interface und Spring Boot liefert zur Laufzeit die passende Implementierung automatisch nach.

Durch das Erben von JPA-Repository erhält man Zugrff auf vordefinierte Standard-Methoden, wie:
- save(Entity)
- findById(Long)
- findAll()

**Beispiel aus dem Habit Interface:**

`List<HabitEntity> findAllByUser_Id(Long userId);`

JPA parst den Namen automatisch und generiert das passende SQL für die Datenbank SQLite.
- find -> SELECT
- All -> *
- By -> WHERE
- User_Id -> user_id = ?

Anschließend führt es die Abfrage aus und verwandelt die Zeilen der Tabelle in Java-Objekte um.

### GUI
#### GUI vorhanden
Es ist eine GUI vorhanden über die sich alle Programmfunktionen ausführen lassen.

#### Austauschbarkeit
Es befindet sich keine Logik im UI-Code

#### Asynchrone Anfragen
Alle Anfragen werden asynchron aufgerufen (async function + await), bei potentiellen langläufigen Abfragen (bsw. eine lange Habit-Liste), führt dies nicht zum Einfrieren der Oberfläche.
