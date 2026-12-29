# Parking Garage Manager

The frontend prototype is in [`web/web-garage/`](./web/web-garage). It provides six Vue 3 views
(Dashboard, Parking Spots, Check-In, Check-Out, Parking History, and Garage Administration), Vue Router
navigation, and an Axios client shaped around the planned `/api/v1` REST contract.

## Run the frontend

Requirements: Node.js 18.12+ and npm.

```powershell
cd web\web-garage
npm install
npm start
```

`npm start` runs the Vite development server; open `http://localhost:3000`. Vue and
the Vue SFC compiler are pinned to 3.2.47, with Vue Router 4.5.1 pinned for
compatibility with that Vue version and Vite 5 for Node 18 compatibility.
Webpack 5 remains the production build tool (`npm run build`). The app starts in
**demo mode** so it works before the backend exists. Demo changes are stored in the
browser's local storage.

To connect to the planned Spring Boot API, set `USE_DEMO_DATA=false` and optionally
`API_PROXY_TARGET=http://localhost:8080` in the environment before starting the
Vite development server. The development server proxies `/api` requests to that target;
the frontend API base URL defaults to `/api/v1`.

The expected response shapes are represented by `web/web-garage/src/services/demoGarage.js`.
When wiring in the backend, keep those fields aligned with the API DTOs, especially
the dashboard summary, spot locations, and parking-session timestamps.

Garage Administration uses `GET /api/v1/garages` and `POST /api/v1/garages`
with `{ "name": "...", "floorCount": 1 }`. Each created floor is provisioned
with bays A and B, each containing five available spots. In demo mode this
configuration is saved in browser local storage.

The selected garage is shared across the garage, dashboard, spots, check-in,
check-out, and history views. Read endpoints accept a `garageId` query parameter;
check-in and check-out requests include `garageId` in their JSON body.
