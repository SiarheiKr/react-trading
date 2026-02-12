# Securities Settlement Platform

A full-stack implementation for securities settlement processing:

- **Backend**: Kotlin + Spring Boot API that accepts MT540-MT543 SWIFT settlement orders, books settlements, and generates confirmation SWIFT messages.
- **Frontend**: React UI to submit SWIFT messages, view booking status, and inspect generated confirmations.

## Backend

```bash
cd backend
mvn spring-boot:run
```

API endpoints:

- `POST /api/settlements/swift` (`text/plain`) - submit raw SWIFT message.
- `GET /api/settlements` - list booked settlements and confirmations.

## Frontend

```bash
cd frontend
npm install
npm run dev
```

The Vite dev server proxies `/api` to `http://localhost:8080`.
