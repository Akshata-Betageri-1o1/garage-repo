# Parking Garage Manager

The Vue 3 frontend is in [`web/web-garage/`](./web/web-garage). The Spring Boot API is in this
repository's `src/` tree and uses the `/api/v1` REST prefix.

## Run the frontend

Requirements: Node.js 18.12+ and npm.

```powershell
cd web\web-garage
npm install
npm start
```

`npm start` runs the Vite development server; open `http://localhost:3000`. Vue and
the Vue SFC compiler are pinned to 3.2.47, Vue Router 4.5.1, and Vite 5 for Node 18
compatibility. Webpack 5 remains the production build tool. The frontend requires
the Spring Boot API to be running.

The frontend calls the Spring Boot API at `/api/v1`. Vite and webpack dev servers
proxy `/api` requests to `http://localhost:8081`.

## Backend

The backend targets Java 17 and Spring Boot 4.1.4 and uses Oracle. Automated tests
use JUnit 5 and Mockito without connecting to a database. The application validates
against a manually provisioned schema;
it does not run schema migrations or create production tables at startup.

The local profile uses Oracle XE at `jdbc:oracle:thin:@//localhost:1521/xe`,
schema/user `GARAGE`, and requires `DB_PASSWORD`. `DB_URL` and `DB_USERNAME`
can override the local defaults. Activate it with `SPRING_PROFILES_ACTIVE=local`.
The shared JPA configuration sets the default schema to `GARAGE`, uses
`READ_COMMITTED`, and sets a JDBC fetch size of 50.
For Oracle XE 11g, IDs use sequences with insert triggers, and the local profile
uses Hibernate's community `OracleLegacyDialect`.

Configure these environment variables before starting the backend:

| Variable | Default |
| --- | --- |
| `SERVER_PORT` | `8081` |
| `DB_URL` | `jdbc:oracle:thin:@//localhost:1521/xe` in local profile |
| `DB_USERNAME` | `GARAGE` in local profile |
| `DB_PASSWORD` | Required; no default |

Run `database/oracle/01_schema.sql` once to create the Oracle schema. The optional
`database/oracle/02_sample_data.sql` script creates a one-floor sample garage with
two bays and five spots per bay.

The GitHub Actions workflow builds the UI and backend on pushes and pull requests
that change their source, database scripts, or Maven configuration. It uploads the
UI production files and the Maven-built backend JAR as separate artifacts.

| Method | Path | Purpose |
| --- | --- | --- |
| `GET`, `POST` | `/api/v1/garages` | List or create garages |
| `GET`, `PUT` | `/api/v1/garages/{garageId}` | Read or update garage details |
| `PATCH` | `/api/v1/garages/{garageId}/status` | Activate or deactivate a garage |
| `POST` | `/api/v1/garages/{garageId}/floors` | Add a floor with the standard layout |
| `POST` | `/api/v1/floors/{floorId}/bays` | Add a bay with five spots |
| `POST` | `/api/v1/bays/{bayId}/spots` | Add a spot |
| `GET` | `/api/v1/spots?garageId={id}` | List a garage's spots |
| `GET` | `/api/v1/dashboard/summary?garageId={id}` | Read garage utilization summary |
| `POST` | `/api/v1/parking/check-in` | Automatically assign an available spot |
| `POST` | `/api/v1/parking/check-out` | Close an active parking session |
| `GET` | `/api/v1/parking/active?garageId={id}` | List active sessions |
| `GET` | `/api/v1/parking/history?garageId={id}` | Search parking history |

Garage creation accepts `{ "code": "...", "name": "...", "floorCount": 1 }`;
the frontend derives the code from the garage name. Every created floor contains
bays A and B, with five available spots in each bay. Check-in accepts
`{ "garageId": 1, "licensePlate": "AB123" }` and assigns the next available spot
within that garage. Controller, service, and repository tests are isolated in
separate JUnit 5 test classes and use Mockito mocks.

The selected garage is shared across dashboard, spots, check-in, check-out, and
history views. Garage-scoped reads accept a `garageId` query parameter; check-in
and check-out requests include `garageId` in their JSON body.
