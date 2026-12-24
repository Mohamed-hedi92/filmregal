# Filmregal

Eine Web-App für die eigene Filmsammlung mit Quarkus, MongoDB und React. Die Filme stehen nach
Kategorie sortiert im Regal.

**[Live-Demo öffnen](https://filmregal-demo.onrender.com/)** (nach einer Pause braucht der kostenlose Server etwa
eine Minute zum Aufwachen) · [API ausprobieren](https://filmregal-demo.onrender.com/q/swagger-ui/)

![Filmregal mit sechs Filmen](docs/screenshot.png)

## Funktionen

- Filme hinzufügen, bearbeiten und löschen
- Suche nach Titel oder Kategorie
- Eigenes Regal pro Besucher, ohne Anmeldung (über ein Cookie)
- Eingaben werden auf dem Server geprüft, Fehler verständlich angezeigt
- Auch auf dem Handy bedienbar

## Technik

| Bereich  | Eingesetzt |
|----------|------------|
| Backend  | Java 17, Quarkus 3.33, MongoDB mit Panache, Hibernate Validator, OpenAPI mit Swagger UI |
| Frontend | React 19, TypeScript, Vite |
| Tests    | JUnit 5, REST Assured gegen eine echte MongoDB |
| Betrieb  | Docker, Kubernetes, GitHub Actions, Render |

## Starten

**Mit Docker Compose:**

```bash
docker compose up --build
```

Danach läuft die App auf http://localhost:3000 und die API-Dokumentation auf
http://localhost:8081/q/swagger-ui. `docker compose down` beendet alles, `docker compose down -v`
löscht auch die Daten.

**Zum Entwickeln** (Java 17, Maven, Node.js 22):

```bash
docker run -d --name mongodb -p 27017:27017 -e MONGO_INITDB_ROOT_USERNAME=admin -e MONGO_INITDB_ROOT_PASSWORD=password mongo:7
mvn quarkus:dev
```

```bash
cd frontend && npm ci && npm run dev
```

Das Frontend läuft dann auf http://localhost:5173 und leitet API-Aufrufe an Port 8081 weiter.

**Mit Kubernetes** (Minikube, PowerShell):

```powershell
minikube start
minikube docker-env | Invoke-Expression
docker build -t quarkus-mongo-backend:latest .
docker build -t quarkus-mongo-frontend:latest ./frontend
kubectl apply -f k8s/
minikube service frontend -n movie-app
```

**Wie die Live-Demo**, alles in einem Container mit Beispielfilmen:

```bash
docker build -t filmregal -f demo/Dockerfile .
docker run --rm -p 8081:8081 filmregal
```

Die Zugangsdaten in diesem Repository sind nur für die lokale Entwicklung gedacht.

## Tests

Die Tests brauchen die MongoDB aus dem Abschnitt „Zum Entwickeln“.

```bash
mvn test
cd frontend && npm run lint && npm run build
```

## API

| Methode | Pfad                          | Beschreibung          | Antworten     |
|---------|-------------------------------|-----------------------|---------------|
| GET     | `/movies`                     | Alle eigenen Filme    | 200           |
| GET     | `/movies/{id}`                | Ein Film              | 200, 400, 404 |
| GET     | `/movies/title/{title}`       | Filme mit dem Titel   | 200           |
| GET     | `/movies/category/{category}` | Filme einer Kategorie | 200           |
| POST    | `/movies`                     | Film anlegen          | 201, 400, 409 |
| PUT     | `/movies/{id}`                | Film ändern           | 200, 400, 404 |
| DELETE  | `/movies/{id}`                | Film löschen          | 204, 400, 404 |

## Umgebungsvariablen

| Variable        | Standard                 | Bedeutung |
|-----------------|--------------------------|-----------|
| `MONGO_URI`     | lokale MongoDB           | Verbindung zur Datenbank |
| `MONGO_DB`      | `my-mongodb`             | Name der Datenbank |
| `PORT`          | `8081`                   | Port des Backends |
| `SAMPLE_MOVIES` | `false`                  | Beispielfilme für neue Besucher |
| `VITE_API_URL`  | `/movies`                | Adresse der API, beim Bauen des Frontends |

## Aufbau

```
src/main/java/org/acme/   Backend: REST-API, Datenbankzugriff, Besucher-Cookie
src/test/                 Tests
frontend/src/             React-App
k8s/                      Kubernetes-Manifeste
demo/, render.yaml        Container und Einstellungen für die Live-Demo
.github/workflows/        CI: Tests, Build, Docker-Images
```

## Grenzen

- Das Cookie ersetzt keine Anmeldung. Auf einem anderen Gerät beginnt man mit einem neuen Regal.
- In der Live-Demo sind die Daten nach einem Neustart des Servers weg, zum Beispiel nach einer
  längeren Pause.
