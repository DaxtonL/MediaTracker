# Media Tracker

A web app for tracking the movies, shows, games, books and manga you're watching, playing or reading, all in one place instead of spread across separate sites.

**[Try the live demo](https://daxtonl-mediatracker.onrender.com)**. No sign-up needed. It runs on free hosting, so the first load can take a minute or two while the server wakes up.

It began as a Java Swing desktop app and has been rebuilt as a Spring Boot REST API with a React frontend, backed by PostgreSQL.

## Features

- **Multiple trackers.** Keep separate lists, e.g. one for personal media and one for a shared room.
- **Five media types:** movies (minutes), shows (episodes), games (hours), books (pages) and manga (chapters).
- **Status tracking:** Waitlist, Viewing, Finished, On hold, Dropped.
- **Progress logging.** Log a dated viewing with how much you got through. Logging sets the status to Viewing, or Finished once total progress reaches the media's length. The most recent log can be undone, which leaves the status as it is.
- **Priority** and a **rating** from 0 to 10, both optional.
- **Search** by name, **filter** by status, type and rating range, and **sort** by date added, name, priority, rating or progress.

There are no user accounts: anyone who can open the app can see and edit every tracker.

## Tech stack

| Part      | Technology                                                       |
|-----------|------------------------------------------------------------------|
| Backend   | Java 21, Spring Boot 4, Spring Data JPA, Bean Validation, Maven  |
| Database  | PostgreSQL, schema managed by Flyway                             |
| Frontend  | React 19, React Router, Vite                                     |
| Tests     | JUnit 5, Spring Boot Test, MockMvc, H2 (PostgreSQL mode)         |
| Live demo | Render (frontend and backend), Neon (PostgreSQL)                 |
| Self-host | Docker Compose, Caddy (static files, API proxy, automatic HTTPS) |

## Project structure

```text
MediaTracker/
├── backend/                     Spring Boot API
│   ├── src/main/java/com/daxtonl/mediatracker/
│   │   ├── controller/          REST endpoints
│   │   ├── service/             Business logic and transactions
│   │   ├── repository/          Spring Data repositories
│   │   ├── model/               JPA entities (Tracker, Media, ViewLog) and enums
│   │   ├── dto/                 Request/response records with validation
│   │   ├── importer/            Startup import of old Swing app JSON files
│   │   └── demo/                Example data reset for the public demo
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   ├── application-demo.properties
│   │   ├── demo/                Example trackers for the public demo
│   │   └── db/migration/        Flyway SQL migrations
│   ├── api.http                 Example requests for every endpoint
│   ├── docker-compose.yml       Local PostgreSQL only (for development)
│   └── Dockerfile               Used by Render and Docker Compose
├── frontend/                    React app
│   ├── src/pages/               Tracker list and tracker pages
│   ├── src/components/          Modals and shared UI pieces
│   ├── Caddyfile                Web server config for Docker Compose
│   └── Dockerfile               Used by Docker Compose
├── data/                        Optional: old Swing app JSON files to import (git-ignored)
├── docker-compose.yml           Full stack for self-hosting
├── render.yaml                  Free public demo on Render
└── .env.example                 Docker Compose settings template
```

## Running locally

### Requirements

- Java 21
- Node.js 22.22 or newer
- PostgreSQL 17, installed locally or run with Docker

### 1. Start PostgreSQL

The backend connects to database `mediatracker` on `localhost:5432` with user `mediatracker`, password `mediatracker`.

With Homebrew:

```bash
brew install postgresql@17
brew services start postgresql@17
export PATH="$(brew --prefix postgresql@17)/bin:$PATH"   # Homebrew doesn't add this version to your PATH
createuser mediatracker
psql -d postgres -c "alter user mediatracker password 'mediatracker'"
createdb -O mediatracker mediatracker
```

Or with Docker:

```bash
cd backend
docker compose up -d
```

To use a different database, set `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` before starting the backend.

### 2. Start the backend

```bash
cd backend
./mvnw spring-boot:run
```

The API runs on http://localhost:8080. On startup, Flyway creates or updates the tables. If there is a `data/` folder, the old Swing app's tracker files in it are then imported, except files whose names start with `test`. Trackers that already exist in the database are skipped, so restarting doesn't create duplicates. To turn the import off, set `mediatracker.import.enabled=false` in `application.properties`.

In VS Code, you can use the **Backend (Spring Boot)** launch configuration instead.

### 3. Start the frontend

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. Vite forwards `/api` requests to the backend on port 8080.

## Tests

```bash
cd backend
./mvnw test
```

The tests use an in-memory H2 database in PostgreSQL mode, so they don't need a running Postgres. Flyway still applies the real migrations to it, so most migration mistakes fail the tests. H2 isn't identical to PostgreSQL, so also start the app against a real one after changing a migration or query.

## API

All endpoints are under `/api`. [`backend/api.http`](backend/api.http) has example requests for each one, including error cases.

| Method | Path                              | Description                                                                            |
|--------|-----------------------------------|----------------------------------------------------------------------------------------|
| GET    | `/api/trackers`                   | List trackers with their media counts                                                  |
| POST   | `/api/trackers`                   | Create a tracker: `{ "name": "Games" }`                                                |
| GET    | `/api/trackers/{id}`              | Get one tracker                                                                        |
| GET    | `/api/trackers/{id}/media`        | List a tracker's media. Optional filters: `status`, `type`, `minRating`, `maxRating`   |
| POST   | `/api/trackers/{id}/media`        | Add media: `{ "name", "type", "length", "priority" }`                                  |
| GET    | `/api/media/{id}`                 | Get media with its full viewing history                                                |
| PATCH  | `/api/media/{id}`                 | Update any of `name`, `type`, `status`, `length`, `priority`, `rating`. Omitted or `null` fields stay unchanged |
| DELETE | `/api/media/{id}`                 | Remove media                                                                           |
| POST   | `/api/media/{id}/logs`            | Log a viewing: `{ "viewedOn": "2026-11-23", "viewProgress": 3 }`                        |
| DELETE | `/api/media/{id}/logs/latest`     | Undo the most recent viewing                                                           |

Invalid input returns `400`, unknown IDs return `404`, and a duplicate name returns `409`. Tracker names must be unique, and media names must be unique within their tracker. Names can be up to 255 characters.

## Database changes

Hibernate checks the schema but never changes it. To change an entity:

1. Update the entity class in `model/`.
2. Add a new migration in `backend/src/main/resources/db/migration/`, named with the next version number, e.g. `V2__add_notes_to_media.sql`. Never edit a migration that has already been applied.
3. Run `./mvnw test` to check that the migration and entities match, then start the app against PostgreSQL.

Adding a value to `MediaType` or `Status` also needs a migration, because the `media` table has check constraints listing the allowed values.

## Live demo

The public demo at https://daxtonl-mediatracker.onrender.com runs on free hosting: the frontend and backend on [Render](https://render.com) and the database on [Neon](https://neon.com). Render builds everything from this repo, so Docker isn't needed locally.

Everyone shares the same example trackers. The data resets every time the backend starts, and at 3:00 AM Mountain Time if it is running. The free backend sleeps after 15 idle minutes, so the first visit after that takes a minute or two to load.

> **Warning:** the `demo` profile deletes everything in its database. It has no default database settings, so it won't start unless `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` are set. Never point it at a database you want to keep.

To set up your own copy:

1. Create a Neon project and open its connection details. Turn connection pooling **off** to get the direct address.
2. In Render, choose **New > Blueprint** and select your fork of this repo. Enter the Neon details when asked:
   - `DB_URL`: `jdbc:postgresql://<host>/<database>?sslmode=require` (no username or password in it)
   - `DB_USERNAME` and `DB_PASSWORD`
3. Change the service names in `render.yaml` if Render says they are taken. Then check the addresses it assigned and update `DEMO_ALLOWED_ORIGINS` (the frontend's address) and `VITE_API_URL` (the backend's address) to match.
4. Share the frontend's address, not the API's.

The example data is in `backend/src/main/resources/demo/`.

## Self-hosting with Docker Compose

The root `docker-compose.yml` runs three containers:

- **web:** Caddy serves the built frontend and forwards `/api` to the backend.
- **backend:** the Spring Boot API.
- **db:** PostgreSQL, with its data in a Docker volume.

Only `web` is reachable from outside, on ports 80 and 443.

On a Linux server with Docker installed:

```bash
git clone <repo-url> && cd MediaTracker
cp .env.example .env   # set DB_PASSWORD, and SITE_ADDRESS if you have a domain
docker compose up -d --build
```

If `SITE_ADDRESS` is set to a domain whose DNS points at the server, Caddy gets an HTTPS certificate for it automatically. Otherwise the site is served over plain HTTP on port 80.

To update, run `git pull && docker compose up -d --build`.

The app starts with an empty database, because the JSON import is turned off here. Unlike the demo, its data is never reset. With no user accounts, anyone who can reach the server can edit the data.
