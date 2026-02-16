# Dataset API - JSON Group By and Sort By Operators

A Spring Boot REST API for managing JSON dataset records with dynamic group-by and sort-by operations.

## Features

- Insert JSON records into named datasets
- Query datasets with dynamic grouping
- Query datasets with dynamic sorting
- Flexible JSON schema support
- H2 in-memory database (easily switchable to PostgreSQL)
- Comprehensive error handling
- Unit and integration tests

## Tech Stack

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- H2 Database
- Lombok
- JUnit 5
- Maven

## Prerequisites

- Java 17 or higher
- Maven 3.6+

## Getting Started

### 1. Clone the repository

```bash
git clone <repository-url>
cd dataset-api
```

### 2. Build the project

```bash
mvn clean install
```

### 3. Run the application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Access H2 Console (Optional)

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:datasetdb`
- Username: `sa`
- Password: (leave blank)

## API Endpoints

### 1. Insert Record

**Endpoint:** `POST /api/dataset/{datasetName}/record`

**Description:** Insert a JSON record into a specific dataset

**Request Example:**

```bash
curl -X POST http://localhost:8080/api/dataset/employee_dataset/record \
  -H "Content-Type: application/json" \
  -d '{
    "id": 1,
    "name": "John Doe",
    "age": 30,
    "department": "Engineering"
  }'
```

**Response:**

```json
{
  "message": "Record added successfully",
  "dataset": "employee_dataset",
  "recordId": 1
}
```

### 2. Query Dataset with Group By

**Endpoint:** `GET /api/dataset/{datasetName}/query?groupBy={fieldName}`

**Description:** Query dataset and group records by a specific field

**Request Example:**

```bash
curl -X GET "http://localhost:8080/api/dataset/employee_dataset/query?groupBy=department"
```

**Response:**

```json
{
  "groupedRecords": {
    "Engineering": [
      {
        "id": 1,
        "name": "John Doe",
        "age": 30,
        "department": "Engineering"
      },
      {
        "id": 2,
        "name": "Jane Smith",
        "age": 25,
        "department": "Engineering"
      }
    ],
    "Marketing": [
      {
        "id": 3,
        "name": "Alice Brown",
        "age": 28,
        "department": "Marketing"
      }
    ]
  },
  "sortedRecords": null
}
```

### 3. Query Dataset with Sort By

**Endpoint:** `GET /api/dataset/{datasetName}/query?sortBy={fieldName}&order={asc|desc}`

**Description:** Query dataset and sort records by a specific field

**Request Example:**

```bash
curl -X GET "http://localhost:8080/api/dataset/employee_dataset/query?sortBy=age&order=asc"
```

**Response:**

```json
{
  "groupedRecords": null,
  "sortedRecords": [
    {
      "id": 2,
      "name": "Jane Smith",
      "age": 25,
      "department": "Engineering"
    },
    {
      "id": 3,
      "name": "Alice Brown",
      "age": 28,
      "department": "Marketing"
    },
    {
      "id": 1,
      "name": "John Doe",
      "age": 30,
      "department": "Engineering"
    }
  ]
}
```

### 4. Query All Records

**Endpoint:** `GET /api/dataset/{datasetName}/query`

**Description:** Retrieve all records without grouping or sorting

**Request Example:**

```bash
curl -X GET "http://localhost:8080/api/dataset/employee_dataset/query"
```

## Postman Collection

You can import the following requests into Postman:

1. **Insert Record**
   - Method: POST
   - URL: `http://localhost:8080/api/dataset/employee_dataset/record`
   - Body (raw JSON):
   ```json
   {
     "id": 1,
     "name": "John Doe",
     "age": 30,
     "department": "Engineering"
   }
   ```

2. **Group By Query**
   - Method: GET
   - URL: `http://localhost:8080/api/dataset/employee_dataset/query?groupBy=department`

3. **Sort By Query**
   - Method: GET
   - URL: `http://localhost:8080/api/dataset/employee_dataset/query?sortBy=age&order=asc`

## Running Tests

Execute all tests:

```bash
mvn test
```

Run specific test class:

```bash
mvn test -Dtest=DatasetServiceImplTest
```

## Database Configuration

### Using PostgreSQL (Production)

Update `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/datasetdb
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

## Error Handling

The API includes comprehensive error handling:

- **400 Bad Request** - Invalid JSON or query parameters
- **404 Not Found** - Dataset not found
- **500 Internal Server Error** - Unexpected errors

Error response format:

```json
{
  "timestamp": "2024-02-16T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Field 'department' not found in some records"
}
```

## Project Structure

```
src/
├── main/
│   ├── java/com/dataset/api/
│   │   ├── controller/      # REST controllers
│   │   ├── service/         # Business logic
│   │   ├── repository/      # Data access
│   │   ├── entity/          # JPA entities
│   │   ├── dto/             # Data transfer objects
│   │   ├── exception/       # Custom exceptions
│   │   └── DatasetApiApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/dataset/api/
        ├── service/         # Service tests
        └── controller/      # Controller tests
```

## Design Patterns Used

- **Service Layer Pattern** - Separation of business logic
- **Repository Pattern** - Data access abstraction
- **DTO Pattern** - Clean request/response objects
- **Exception Handling Pattern** - Centralized error handling

## Future Enhancements

- Pagination support
- Multiple field sorting
- Filtering capabilities
- Authentication and authorization
- Caching layer
- API documentation with Swagger/OpenAPI

## License

This project is developed as part of a technical assessment.
