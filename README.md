# Bulk Data Management System

A full-stack application designed to manage employee records efficiently with support for bulk operations, CSV import/export, and employee data management.

## Project Overview

The Bulk Data Management System consists of two independent applications:

- **Frontend:** React.js with Vite
- **Backend:** Java Spring Boot REST API
- **Database:** PostgreSQL
- **API Documentation:** Swagger / OpenAPI
- **Containerization:** Docker

## Project Structure

```text
bulk-data-management/
│
├── bulk-data-management-frontend/
│   ├── src/
│   ├── public/
│   ├── Dockerfile
│   ├── package.json
│   └── README.md
│
├── bulk-data-management/
│   ├── src/
│   ├── pom.xml
│   ├── Dockerfile
│   └── README.md
│
└── README.md
```

## Features

- Add individual and multiple employee records.
- Update employee information.
- Delete individual employee records.
- Bulk delete selected employees.
- Search and filter employee records.
- Import employee data using CSV files.
- Export employee records to CSV.
- View employee statistics and dashboard information.
- REST API integration.
- Interactive API documentation using Swagger.

## Technologies Used

### Frontend
- React.js
- Vite
- JavaScript
- Axios
- CSS

### Backend
- Java
- Spring Boot
- Spring Data JPA
- Maven
- REST APIs
- Swagger / OpenAPI

### Database and Tools
- PostgreSQL
- Docker
- Git and GitHub

## Application URLs

| Component | URL |
|---|---|
| Frontend | http://localhost:3000/ |
| Backend | http://localhost:8080/ |
| Employee API | http://localhost:8080/api/employees |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

## Getting Started

### Prerequisites

Install the following:

- Java Development Kit
- Maven
- Node.js and npm
- PostgreSQL
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/pjkri123/bulk-data-management.git
cd bulk-data-management
```

### 2. Start the Backend

Navigate to the backend directory:

```bash
cd bulk-data-management-backend
```

Build and run:

```bash
mvn clean install
mvn spring-boot:run
```

Make sure PostgreSQL is running and the database connection is configured correctly.

### 3. Start the Frontend

Open another terminal and navigate to the frontend directory:

```bash
cd bulk-data-management-frontend
```

Install dependencies:

```bash
npm install
```

Start the application:

```bash
npm run dev
```

Open http://localhost:3000/ in your browser.

## API Documentation

Swagger UI provides interactive documentation for exploring and testing the backend REST APIs.

http://localhost:8080/swagger-ui.html

## Docker

Both frontend and backend have separate Docker configurations.

Build the backend image:

```bash
cd bulk-data-management-backend
docker build -t bulk-data-backend .
```

Build the frontend image:

```bash
cd bulk-data-management-frontend
docker build -t bulk-data-frontend .
```

Refer to the individual frontend and backend README files for detailed Docker instructions.

## Future Enhancements

- Authentication and authorization.
- Advanced data validation.
- Improved bulk processing performance.
- Pagination and sorting.
- Enhanced reporting and analytics.

## Author

**Puja Kumari**

GitHub: https://github.com/pjkri123
