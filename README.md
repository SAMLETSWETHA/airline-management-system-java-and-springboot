# Airline Management System (Backend REST API)

Welcome to the **Airline Management System**, a professional, enterprise-grade backend service built using **Java 17, Spring Boot 3.2.5, MySQL, Maven, Spring Data JPA, and Spring Security 6.x**.

This project implements a solid, multi-layered architecture featuring secure role-based access control, request validation, automated seat allocations, cancellation refunds, custom transactional services, global exception handling, and auto-seeding.

---

## Key Core Competencies Demonstrated

### 🧩 1. Clean OOP (Object-Oriented Programming) Architecture
The project strictly implements foundational OOP guidelines:
- **Abstraction**: Services are defined as interfaces (e.g., `FlightService`, `BookingService`) to completely abstract business implementation specifics from the presentation controller layer.
- **Encapsulation**: Private state variables in domain entities and DTOs with secure, standardized getters and setters.
- **Inheritance & Polymorphism**: Custom, unified exception hierarchy (extending `RuntimeException`) combined with global polymorphism to handle mapping errors seamlessly.

### ⚡ 2. Custom DSA (Data Structures & Algorithms) Implementations
Rather than relying entirely on databases, this service incorporates pure Java, highly-optimized DSA algorithms to demonstrate complete computational problem-solving mastery:
- **Divide and Conquer (MergeSort - $O(N \log N)$)**: Located inside `FlightServiceImpl.java`, this is a custom, in-memory **MergeSort** algorithm used to sort flights dynamically by *Price* or *Departure Time* before returning search results to clients.
- **Binary Search ($O(\log N)$)**: Wrote a standard custom **Binary Search** algorithm to instantly locate flight records in sorted arrays in memory by their alphanumeric flight numbers.
- **2D Seating Grid Adjacent Allocation**: Located in `BookingServiceImpl.java`, when booking multiple tickets in a single request, the system parses seat availability using a virtual **2D Boolean Matrix (Rows x 6 Seats)** and applies a **sliding-window search algorithm** to automatically find and allocate **consecutive, adjacent seats** for the passengers!

### 🧪 3. Robust Automated Testing (JUnit 5 & Mockito)
Includes a fully mocked test suite containing comprehensive unit tests:
- **`BookingServiceImplTest.java`**: Uses Mockito to verify customer registrations, transaction validations, seat decrements, custom seat assignments, and refund cancellations.
- **`FlightServiceImplTest.java`**: Verifies compilation, MergeSort algorithmic sorting correct sorting orders (by price/departure), and Binary Search index outcomes.

---

## Technical Stack
- **Framework**: Spring Boot 3.2.5 (Spring MVC, Spring Security, Spring Data JPA)
- **Language**: Java 17
- **Database**: MySQL 8.0 / Hibernate
- **Build Tool**: Maven 3
- **Containerization**: Docker (Multi-stage build)
- **Authentication**: HTTP Basic Auth (Stateless session)
- **Deployment Platform**: Cloud-Ready (Dockerized, optimized for Google Cloud Run & Cloud SQL)

---

## Project Structure & Architecture
The system conforms to a strict layered design standard:

```
src/main/java/com/airline/
├── config/         # Security configuration, CORS settings, & Bean initializers
├── controller/     # REST Controllers exposing the endpoints
├── dto/            # Data Transfer Objects for requests and responses (with validation)
├── entity/         # Domain JPA Entities (Hibernate mappings & DB structure)
├── exception/      # Custom exception classes & Global HTTP controller advice
├── repository/     # Data Access layer extending JpaRepository
└── service/        # Business Logic Interfaces and Implementations
```

---

## Database Design (MySQL)
The system leverages five interconnected tables mapping complex relational properties:
1. **`users`**: Customer data (username, email, encrypted password, phone).
2. **`admins`**: Management staff accounts for flight and system logistics.
3. **`flights`**: Plane schedules (origins, destinations, timings, capacity, prices).
4. **`bookings`**: Customer ticket reservations (status, unique alphanumeric booking IDs, total paid).
5. **`passengers`**: Passenger detailed profiles associated with booking tickets.

*Hibernate is configured to automatically manage and apply schema updates (`ddl-auto=update`). If you wish to create the database manually, refer to [schema.sql](file:///c:/Users/SwethaShankar/airline/schema.sql).*

---

## Complete REST API Endpoints

### 1. User APIs (Customers)
| Method | Endpoint | Description | Auth Required | Request Body |
| :--- | :--- | :--- | :--- | :--- |
| **POST** | `/api/users/register` | Register a new customer | None | `UserRegisterDTO` |
| **GET** | `/api/users/login` | Authenticate customer | Basic Auth (User) | None |
| **GET** | `/api/users/profile` | View account details | Basic Auth (User) | None |
| **PUT** | `/api/users/profile` | Edit user profile | Basic Auth (User) | `UserUpdateDTO` |

### 2. Flight APIs (Schedules)
*Supports optional in-memory DSA MergeSort using the query param `?sortBy=price` or `?sortBy=departure`.*
| Method | Endpoint | Description | Auth Required | Request Body |
| :--- | :--- | :--- | :--- | :--- |
| **GET** | `/api/flights/view-all` | List all flight schedules | None | None |
| **GET** | `/api/flights/search` | Search by source/destination | None | Query Params |
| **GET** | `/api/flights/{id}` | View detailed flight profile | None | None |
| **POST** | `/api/flights` | Add a new flight schedule | Basic Auth (Admin) | `FlightDTO` |
| **PUT** | `/api/flights/{id}` | Update flight particulars | Basic Auth (Admin) | `FlightDTO` |
| **DELETE** | `/api/flights/{id}` | Remove flight schedule | Basic Auth (Admin) | None |

### 3. Booking APIs (Ticketing)
| Method | Endpoint | Description | Auth Required | Request Body |
| :--- | :--- | :--- | :--- | :--- |
| **POST** | `/api/bookings/book` | Book passenger tickets | Basic Auth (User) | `BookingRequestDTO` |
| **POST** | `/api/bookings/cancel/{id}` | Cancel ticket (restores seats) | Basic Auth (User/Admin) | None |
| **GET** | `/api/bookings/history` | View personal booking history | Basic Auth (User) | None |
| **GET** | `/api/bookings/{id}` | View ticket booking details | Basic Auth (User/Admin) | None |

### 4. Administrative APIs (Management)
| Method | Endpoint | Description | Auth Required | Request Body |
| :--- | :--- | :--- | :--- | :--- |
| **GET** | `/api/admin/login` | Authenticate administrator | Basic Auth (Admin) | None |
| **GET** | `/api/admin/bookings` | View every system reservation | Basic Auth (Admin) | None |
| **GET** | `/api/admin/passengers` | View all passenger records | Basic Auth (Admin) | None |

---

## Local Getting Started Guide

### 1. Database Configuration
Make sure MySQL server is running, then log in and create the database:
```sql
CREATE DATABASE airline_db;
```
Configure your credentials in `src/main/resources/application.properties` by updating `spring.datasource.password` and `spring.datasource.username`.

### 2. Auto-Seeding on Startup
To make testing instantly functional, the system **auto-seeds** default data if the tables are empty upon launching:
- **Default Customer**: username `user` | password `user123`
- **Default Administrator**: username `admin` | password `admin123`
- **Seeded Flights**: 3 long-haul flights (Air India, United Airlines, and Emirates) are populated automatically.

### 3. Build & Run
From the root folder `c:\Users\SwethaShankar\airline`, compile and execute the application:
```bash
# Compile and build
mvn clean package -DskipTests

# Run the executable JAR
java -jar target/airline-management-system-0.0.1-SNAPSHOT.jar
```
The application will boot up at `http://localhost:8080`.

*For IDE configurations, review the detailed [IntelliJ IDEA Setup Guide](file:///c:/Users/SwethaShankar/airline/intellij_setup_guide.md).*

---

## Docker Execution (Local Container)
Compile and launch using Docker for complete isolation:

```bash
# Build the Docker image (Multi-stage compile)
docker build -t airline-management-system .

# Run the container linking to your host database (adjust DB IP/passwords as necessary)
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/airline_db \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=root \
  airline-management-system
```

---

## Google Cloud Deployment Guide (Cloud Run + Cloud SQL)

Follow this professional guide to deploy your Airline Management System onto the cloud using **Google Cloud Run (Serverless)** and **Google Cloud SQL (Managed MySQL)**.

### Step 1: Initialize Google Cloud SDK
Log in to your GCP Console and set up your active CLI environment:
```bash
# Authenticate CLI
gcloud auth login

# Set your target project ID
gcloud config set project YOUR_PROJECT_ID
```

### Step 2: Enable Necessary Google Cloud APIs
Enable the managed database, build, container registry, and serverless runtime APIs:
```bash
gcloud services enable \
  run.googleapis.com \
  sqladmin.googleapis.com \
  containerregistry.googleapis.com \
  cloudbuild.googleapis.com
```

### Step 3: Create a Google Cloud SQL MySQL Instance
Provision a highly-available, serverless-friendly managed MySQL instance:
```bash
gcloud sql instances create airline-mysql-db \
  --database-version=MYSQL_8_0 \
  --tier=db-f1-micro \
  --region=us-central1
```

Set the database root password and create the schema:
```bash
# Set root password
gcloud sql users set-password root --instance=airline-mysql-db --password=YOUR_SECURE_PASSWORD

# Create the schema database
gcloud sql databases create airline_db --instance=airline-mysql-db
```

### Step 4: Build and Push Docker Image to GCR
Leverage **Google Cloud Build** to build and host your multi-stage Spring Boot container:
```bash
gcloud builds submit --tag gcr.io/YOUR_PROJECT_ID/airline-system .
```

### Step 5: Deploy the Service to Google Cloud Run
Deploy the application and link it directly to the Cloud SQL instance using the Cloud SQL proxy socket connection:
```bash
gcloud run deploy airline-system \
  --image gcr.io/YOUR_PROJECT_ID/airline-system \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --add-cloudsql-instances YOUR_PROJECT_ID:us-central1:airline-mysql-db \
  --set-env-vars="PORT=8080,SPRING_DATASOURCE_URL=jdbc:mysql:///airline_db?cloudSqlInstance=YOUR_PROJECT_ID:us-central1:airline-mysql-db&socketFactory=com.google.cloud.sql.mysql.SocketFactory,SPRING_DATASOURCE_USERNAME=root,SPRING_DATASOURCE_PASSWORD=YOUR_SECURE_PASSWORD"
```

Once the command finishes executing, GCP will display the public URL for your deployed backend:
`https://airline-system-xxxxxx.a.run.app`

---

## Testing API Endpoints (Postman Collection)
1. Launch **Postman**.
2. Click **Import** in the top navigation panel.
3. Choose the [AirlineManagementSystem.postman_collection.json](file:///c:/Users/SwethaShankar/airline/AirlineManagementSystem.postman_collection.json) file.
4. Set the collection-level variables:
   - `baseUrl`: Set to `http://localhost:8080` (local) or your public cloud URL (`https://...`).
5. Execute the operations in sequence:
   - **Register User** (creates custom account).
   - **Search Flights** (fetches seeded flights).
   - **Book Ticket** (makes reservations, allocates consecutive seats starting at `1A`, returns booking ID `AL-XXXXXX`).
   - Copy the generated booking ID, set it to the variable `bookingId`, and run **View Booking Details** or **Cancel Booking**!
