# kigali-clinic-office-management

Office management module for Kigali Clinic built with Spring Boot and React.

## Features Implemented
- Save offices via `POST /api/offices/save`
- View all offices via `GET /api/offices`
- Search offices in real time by office name or office number
- Delete offices via `DELETE /api/offices/{officeNumber}`

## Tech Stack
- **Backend:** Java, Spring Boot, Spring Data JPA, CORS configuration (`CorsConfig`)
- **Frontend:** React (Vite), Axios

## Running the Project
1. **Backend:** Start the Spring Boot application on `http://localhost:8080`.
2. **Frontend:** Open the frontend folder, run `npm install`, and run `npm run dev`.

## Search Feature Screenshots
![Search by Office Number](<Screenshots/Screenshot 2026-11-29 143748.png>)
![Search by Office Name](<Screenshots/Screenshot 2026-11-29 143850.png>)
![Office List](<Screenshots/Screenshot 2026-11-29 161900.png>)
