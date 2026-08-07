# Customer Service

The Customer Service is a core microservice in the banking architecture responsible for managing customer profiles. It is built using Spring Boot 3, Spring Data JPA, and Oracle Database.

## Features
- **Customer Management**: Create and manage customer profiles.
- **Data Validation**: Enforces valid email formats and required fields.
- **KYC Status Tracking**: Tracks the verification status of a customer (`ACTIVE`, `PENDING_KYC`, `SUSPENDED`). Defaults to `PENDING_KYC` upon creation.
- **Unique Constraints**: Ensures no two customers can register with the same email address.
- **Automated CI/CD**: Fully containerized and includes a Jenkins pipeline for automated testing and deployment.

## API Endpoints & cURL Commands

By default, this service runs locally on port `8081`.

### 1. Create a New Customer
Creates a new customer profile.
- **Endpoint**: `POST /api/customers`
- **cURL Command**:
```bash
curl -X POST http://localhost:8081/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john.doe@example.com",
    "status": "ACTIVE"
  }'
```

### 2. Get All Customers
Retrieves a list of all customers in the system.
- **Endpoint**: `GET /api/customers`
- **cURL Command**:
```bash
curl -X GET http://localhost:8081/api/customers
```

### 3. Get Customer By ID
Retrieves the details of a specific customer using their internal database ID.
- **Endpoint**: `GET /api/customers/{id}`
- **cURL Command**:
```bash
curl -X GET http://localhost:8081/api/customers/1
```
