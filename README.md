# BankMind AI

Demo-first banking knowledge intelligence platform. The project uses a Spring Boot modular monolith and Angular frontend with mock infrastructure; no Docker is required.

## Local demo

Java 21+ and Node.js 20+ are required.

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

The demo backend runs at `http://localhost:8081`.

### Frontend

```bash
cd frontend
npm start
```

The frontend runs at `http://localhost:4200`.

## Demo users

| Username | Password | Role |
|---|---|---|
| admin | demo123 | ADMIN |
| john.cs | demo123 | CUSTOMER_SERVICE |
| mary.credit | demo123 | CREDIT_OFFICER |
| david.comp | demo123 | COMPLIANCE_OFFICER |
| peter.it | demo123 | IT_ADMIN |
