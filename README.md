# Parking Garage Manager

Garage creation accepts `{ "code": "...", "name": "...", "floorCount": 1 }`;
the frontend derives the code from the garage name. Every created floor contains
bays A and B, with five available spots in each bay. 

The Vue 3 frontend is in [`web/web-garage/`](./web/web-garage). The Spring Boot API is in this
repository's `src/` tree and uses the `/api/v1` REST prefix.

## Run the frontend

Requirements: Node.js 18.12+ and npm.

```powershell
cd web\web-garage
npm install
npm start
```

`npm start` runs the Vite development server; open `http://localhost:3000/parklane/`. Vue and the Vue SFC compiler are pinned to 3.2.47.

The frontend calls the Spring Boot API at `/api/v1`. Vite and webpack dev servers
proxy `/api` requests to `http://localhost:8081`.

## Backend

The backend targets Java 17 and Spring Boot 4.1.4. The default `local` profile uses
an in-memory H2 database and recreates its schema on startup.

```powershell
mvn clean install
mvn spring-boot:run
```

With the default `local` profile, open the H2 console at
`http://localhost:8081/h2-console` and connect using JDBC URL `jdbc:h2:mem:garage`,
username `sa`, and a blank password.

Start with H2 using the default local profile. To use Oracle 11g XE, set
`SPRING_PROFILES_ACTIVE=dev`.

Run `database/oracle/01_schema.sql` once to create the Oracle schema before using
the `dev` profile.

The GitHub Actions workflow builds the UI and backend on pushes and pull requests. It uploads the UI production files and the Maven-built backend JAR as separate artifacts.

Refer Design notes in latest release.
