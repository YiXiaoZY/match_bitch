# Road to Promotion: Match Management System

English | [简体中文](README.zh-CN.md)

A tournament management platform built with Vue 3 and Spring Boot. It supports multi-track match management, standings and knockout stages.

## Features

### Track 1: Robot Combat
- Two rounds of BO2 group matches (10 matches + 1 bye per round)
- The top 8 teams by points advance
- BO3 knockout stage: quarterfinals, semifinals and final
- Drag teams into match slots
- Automatic points and ranking calculation

### Track 2: Obstacle Transport
- Standings table
- Administrators can edit points
- Points can be reset to zero

### Track 3: Visual Recognition
- Standings table
- Administrators can edit points
- Points can be reset to zero

## Tech stack

### Frontend
- Vue 3
- Vite
- Pinia (state management)
- Vue Router
- Axios

### Backend
- Spring Boot 3.2.5
- Spring Data JPA
- Spring Security (Basic Auth)
- MySQL
- Lombok

## Quick start

### Backend

1. Configure the database (edit `backend/src/main/resources/application.yml`)
2. Run:
```bash
cd backend
mvn spring-boot:run
```

### Frontend

1. Install dependencies:
```bash
cd frontend
npm install
```

2. Start the development server:
```bash
npm run dev
```

## Configuration

### Database
Set the following in `backend/src/main/resources/application.yml`:
- Database connection
- Administrator username and password (default: admin/123456)

### Background image
Put the background image at `frontend/public/background.jpg`, or change the path in `frontend/src/style.css`.

## Permissions

- **Administrator**: can perform all operations (drag, edit, save, etc.)
- **Regular user**: read-only, cannot change anything

Default administrator account: `admin` / `123456`

## Deployment

### Build the frontend
```bash
cd frontend
npm run build
```
The output is in `frontend/dist/`.

### Package the backend
```bash
cd backend
mvn clean package
```
The JAR file is in `backend/target/`.
