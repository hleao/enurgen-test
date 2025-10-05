# Enurgen Test

This project contains two main components:
- **Backend Service** (Java 17, Spring Boot)
- **Frontend Web App** (Angular 17)

## Prerequisites

- **Java 17+** (for backend)
- **Node.js 18+** and **npm** (for frontend)

---

## Backend Service

### Location
`service/`

### How to Run

1. **Run with Maven Wrapper:**
   ```sh
   cd service
   ./mvnw spring-boot:run
   ```

3. **Database:**
   - The backend uses SQLite. No configuration is needed.
   - The database file (`enurgen-demo.db`) will be created automatically in the `service` folder the first time you start the backend.

---

## Frontend Web App

### Location
`web-app/`

### How to Run

1. **Install dependencies:**
   ```sh
   cd web-app
   npm install
   ```

2. **Start the development server:**
   ```sh
   npm start
   # or
   ng serve
   ```
   The app will be available at [http://localhost:4200](http://localhost:4200)


---

## Notes
- Ensure the backend is running before using the frontend for full functionality.

---

## Project Structure
- `service/` - Java backend (Spring Boot)
- `web-app/` - Angular frontend

---

