# 04 .1 AI-Tools

In vielen Bereichen bei der Entwicklung unseres HabitRabbit-Projekt haben wir zu verschiedenen KI-Tools gegriffen.
Im folgenden sind die einzelnen Bereiche beschrieben, wie wir die Tools verwendet haben und auch welche Risiken, sowie Chancen wir feststellen konnten.

### Verwendung

**Generierung der Rabbits**

Sämtliche Belohnungs-Rabbits, die wir auf unserer Seite implementiert haben, wurden von Google Gemini auf Grundlage einer Vorlage erstellt.
Da es sich in unserem Projekt nicht um ein einzigartiges Design o.Ä. gedreht hat, war dies der schnellste und bequemste Weg für uns trotzdem ansprechende Rabbit-Belohnungen zu generieren.

*Beobachtung:*
Es hat uns sehr viel Zeit erspart die Bildern mit einem KI-Tool zu generieren. Die Ergebnisse waren für unsere Zwecke absolut ausreichend.
Allerdings würden wir für eine "richtige" Anwendung eine nächträgliche Bearbeitung oder eine gezieltere Beschreibung (Prompt) empfehlen, da vorallem das Design solch einer gamifizierten Anwendung User anspricht und zur Nutzung motiviert.


**Dokumentation**

Bei der Code-Dokumentation hatten wir ebenfalls zu KI-Tools gegriffen.

Folgende Dokumentations-Typen wurden damit generiert:
- JavaDoc: Code-Dokumentation im Backend
- JSDoc: Code-Dokumentation im Frontend
- SpringDoc: Endpunkt-Dokumentation mittels Swagger-UI

Anschließend wurden die generierten Dokumentationen im Detail nochmals von Hand überarbeitet und ggf. angepasst.

**Fehlersuche**

Auch bei auftretenden Fehlern griffen wir zu KI-Tools für eine schnellere Identifizierung der Fehlerquelle.

**Code-Verständnis:**

Aufgrund unserer Entscheidung Systeme wie das Java-Spring Framework und React zu verwenden, mit denen wir uns vorher noch nicht auf diesem Niveau befasst hatten, 
hat uns KI beim Verständnis von Code-Strukturen und einzelnen Code-Snippets sehr geholfen.

### Risiken

- **Abhängigkeit und Kompetenzverlust:**
Junge Entwickler (Junior Devs) wie wir könnten sich zu sehr auf die KI verlassen. 
Wenn man Code nur noch „kopiert“, anstatt ihn zu verstehen, fehlt das Fundament, um Probleme zu lösen, wenn die KI einmal nicht weiter weiß.
- **Kreativität:** KI verwendet schon Bestehendes und verknüpft es neu, aber sie erfindet nichts Neues.
- **Sicherheit:**
Heute ist die KI noch Neuland und verändert sich stets weiter, es ist nicht klar wie sicher die Nutzung bei sensiblen Daten ist.
Wir sehen hier ein Risiko bei der freien Bereitstellung des eigenen Codes, der evtl. geheim bleiben sollte.
Außerdem könnten Angreifer versuchen, KI-Systeme durch geschickte Eingaben dazu zu bringen, bösartigen Code zu generieren.
- **Komplexität:**
Da eine KI meist nicht auf das Gesamtbild schaut, sondern nur auf einzelne Prompts, kann es vor Allem bei der Software-Entwicklung leicht dazu führen,
dass Code generiert wird, der nicht zum bisherigen passt und sich dann "immer im Kreis dreht" oder immer komplexer wird, obwohl es simplere Alternativen gäbe.
### Chancen

- **Enormer Produktivitätsgewinn:**
  KI-Assistenten wie GitHub Copilot oder Cursor übernehmen das Schreiben von „Boilerplate-Code“ (Standardcode wie Getter/Setter oder Konfigurationen).
  Entwickler können sich auf die Architektur und die Geschäftslogik konzentrieren.

- **Schnellere Fehlersuche:**
  KI kann in Sekundenschnelle Stack-Traces analysieren oder Sicherheitslücken im Code finden, die ein Mensch leicht übersieht.

- **Wissensmanagement:**
  KI fungiert als lebendige Dokumentation. Anstatt Stunden in Foren wie Stack Overflow zu suchen, liefert die KI sofort kontextbezogene Erklärungen.
