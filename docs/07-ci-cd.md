# CI/CD — GitLab CI

## Wo ist die Pipeline?

- Hauptpipeline: `.gitlab-ci.yml` im Repository-Root
- Backend-Quellcode: `code/backend` (Maven)
- Frontend-Quellcode: `code/frontend` (Node/React)

## Stages

1. build    — Backend- und Frontend-Builds
2. test     — Unit-/Integrationstests
3. package  — Finales Packaging für `main`
4. release  — Erzeugung und Push von Container-Images (Tag-Pipelines)

## Wichtige Jobs

- backend_build (Stage: **build**)
    - Image: maven (maven:3.9.3-eclipse-temurin-17)
    - Script: `mvn -f code/backend -B -DskipTests clean package`
    - Artefakt: `code/backend/target/*.jar` (kurze Aufbewahrungszeit)
    - Zweck: Erzeugt das Backend-JAR für nachfolgende Schritte

- frontend_build (Stage: **build**)
    - Image: node (node:18)
    - Script: `npm ci --legacy-peer-deps=true` und `npm run build` in `code/frontend`
    - Artefakt: `code/frontend/build` (statische Produktionsdateien)

- backend_test (Stage: **test**)
    - Image: maven (maven:3.9.3-eclipse-temurin-17)
    - Script: `mvn -f code/backend -B test`
    - Reports: JUnit XML (z. B. `code/backend/target/surefire-reports/*.xml`)
    - Bedingung: wird nur ausgeführt, nach commit auf `develop` oder `main`

- package (Stage: **package**)
    - Image: maven (maven:3.9-eclipse-temurin-21)
    - Script: `mvn package`
    - Läuft in der Regel nur auf `main` und erzeugt final paketierte Artefakte

- release-container-tag (Stage: **release**)
    - Läuft nur für Tag-Pipelines (`CI_COMMIT_TAG` gesetzt)
    - Baut und pusht ein Container-Image (aktuell mit Kaniko)
    - Wichtige Flags: `--context`, `--dockerfile` und `--destination ${CI_REGISTRY_IMAGE}:${CI_COMMIT_TAG}`

## Wichtige CI-Variablen, Cache & Artefakte

- Variablen, die in Jobs verwendet werden:
    - `CI_PROJECT_DIR`
    - `CI_COMMIT_TAG`
    - `CI_COMMIT_BRANCH`
    - `CI_REGISTRY_IMAGE`

- MAVEN_OPTS häufig gesetzt auf: `-Dmaven.repo.local=$CI_PROJECT_DIR/.m2/repository`
    - Vorteil: Maven-Abhängigkeiten im Projektcaching halten
- Cache-Pfade:
    - `.m2/repository`
    - `code/frontend/node_modules`
- Artefakte: `expire_in` unterschiedlich definiert (1h für build-, 1w für test-reports)

## Wie ein Release erstellt wird

1. Version/Changelog-Message erstellen
2. Annotiertes Tag lokal erstellen und Changelog hinzufügen
3. Tag-commit pushen

```bash
git tag -a vX.Y.Z -m "## [vX.Y.Z] - <CHANGELOG>"
git push origin vX.Y.Z
```

3. GitLab startet die Tag-Pipeline automatisch. Der gesetze Tag wird vom Release-Job über die CI-Variable (`CI_COMMIT_TAG`) als Image-Tag übernommen.
4. In den Pipeline-Logs kann der Status eingesehen werden und das Container-Image ist hinterlegt unter dem Registry-Pfad `${CI_REGISTRY_IMAGE}:${CI_COMMIT_TAG}`.

## Lokales Testen

- Backend build & tests:

```bash
mvn -f ../code/backend clean package
mvn -f ../code/backend test
```

- Frontend build:

```bash
cd ../code/frontend
npm ci --legacy-peer-deps=true
npm run build
```
