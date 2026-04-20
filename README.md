# Water Quality Monitor

This repository contains a Spring Boot backend, Angular frontend, and C sensor simulator for a water quality monitoring application.

## Prerequisites

- Java 21
- Node.js 20 + npm
- MySQL 8 or compatible external database
- gcc and libcurl development headers for the simulator

## Configure MySQL

Edit this file and set your database credentials:

- [backend/src/main/resources/application.properties](backend/src/main/resources/application.properties)

Or set environment variables before starting the backend:

```bash
export DB_HOST=your-host
export DB_PORT=3306
export DB_NAME=wqm
export DB_USER=your-user
export DB_PASS=your-password
```

## Start Backend

```bash
cd backend
./mvnw spring-boot:run
```

Backend runs at http://localhost:8080.
Swagger UI is available at http://localhost:8080/swagger-ui/index.html.

## Start Frontend

```bash
cd frontend
npm install
npx ng serve
```

Frontend runs at http://localhost:4200.

## Run Sensor Simulator

```bash
cd sensor-simulator
sudo apt-get install libcurl4-openssl-dev
make build
make run
```

## Notes

- Spring Boot auto-creates tables with `spring.jpa.hibernate.ddl-auto=update`.
- Seed data is loaded from `backend/src/main/resources/data.sql`.
- The frontend uses Angular 17 standalone components and routes through the shared layout shell.