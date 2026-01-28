# 08 Wahlthemen

### Schnittstellen
Mit SpringDoc erstellen-----------------------
Warum async oder synch?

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


