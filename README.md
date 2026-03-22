# Bank Account Management System

[![Demo Video](https://img.shields.io/badge/Demo_Video-YouTube-red?style=for-the-badge&logo=youtube)](https://youtu.be/oFJUBmWyZnI)

This project is a Bank Account Management API using the **Event Sourcing** and **CQRS (Command Query Responsibility Segregation)** patterns, built with **Axon Framework** and **Spring Boot**, with **PostgreSQL** serving as the database for both the event store and the projections (read models).

## Architecture

1. **Commands / Aggregates**: The write side uses the `BankAccount` aggregate to validate business rules and apply state changes by publishing events (`AccountCreatedEvent`, `MoneyDepositedEvent`, etc.).
2. **Event Store**: PostgreSQL is used as the event store. The application uses Axon's JPA Event Storage engine instead of Axon Server.
3. **Projections**: The read side listens to events emitted from the aggregate and populates denormalized JPA entities (`CurrentAccountView`, `TransactionHistory`).
4. **Temporal Queries**: Through Axon's `EventStore`, the application stream-reads historical events and dynamically rebuilds complex state from the events without modifying projections.
5. **Snapshots**: Configured to take a snapshot every 5 events on a `BankAccount` aggregate instance for fast aggregate loading.

## Setup Instructions

Ensure you have Docker and Docker Compose installed.

### 1. Database Setup
Start the PostgreSQL database configured for the project:
```bash
docker-compose up -d db
```

### 2. Run the Application
You can run the application directly from Maven or with Docker.

**Using Maven:**
```bash
mvn spring-boot:run
```

**Using Docker Compose (Whole Stack):**
```bash
docker-compose up --build
```

### 3. Environment Variables
You'll need a `.env` file containing the environment configuration (or rely on DEFAULTS matching `docker-compose.yml`). Check `.env.example` as a template.

## API Endpoints

### Command API
- **POST** `/api/accounts`
  ```json
  { "initialBalance": 1000.00, "ownerName": "John Doe" }
  ```
- **POST** `/api/accounts/{accountId}/deposit`
  ```json
  { "amount": 500.00 }
  ```
- **POST** `/api/accounts/{accountId}/withdraw`
  ```json
  { "amount": 200.00 }
  ```
- **POST** `/api/accounts/{accountId}/close`

### Query API
- **GET** `/api/accounts/{accountId}`
  Returns the read model tracking the current state.
- **GET** `/api/accounts/{accountId}/events`
  Returns the entire raw event stream for the given account.
- **GET** `/api/accounts/{accountId}/balance-at/{timestamp}`
  Reconstructs and returns the account balance as it was at the specified ISO 8601 timestamp (e.g., `2023-10-27T10:00:00Z`).

### Admin API (Event Replay)
- **POST** `/api/admin/replay?projectionName=account-views`
  Clears tracking tokens for the specified projection group and streams all stored events again.

You can also test replays using the executable script provided in the root directory:
```bash
./replay-events.sh
```
