# SDLC Checklist

## 1. Requirement Analysis

- Customer can browse books, register, login, manage cart/wishlist, checkout, pay, review, and view notifications.
- Admin can manage books, inventory, users, orders, and reviews.
- System must protect customer-owned resources and admin operations.

## 2. Design

- Microservice architecture with API Gateway.
- Database-per-service pattern using MySQL schemas.
- JWT-based authentication with role and user identity propagated through gateway headers.
- Diagrams are maintained in this folder as Mermaid Markdown.

## 3. Implementation

- React frontend with centralized Axios API layer.
- Spring Boot services with repository-service-controller layering.
- Environment-based secret management.
- SLF4J/Logback logging.

## 4. Testing

- JUnit 5 and Mockito unit tests for backend service logic.
- Jest tests for frontend utility logic.
- Recommended next step: integration tests with Testcontainers.

## 5. Code Quality

- SonarQube configuration is available at `sonar-project.properties`.
- Run Maven tests and frontend tests before scanning.

## 6. Deployment

- Docker Compose starts MySQL, gateway, backend services, and frontend.
- `.env` provides runtime credentials.

## 7. Maintenance

- Rotate leaked credentials before production use.
- Keep database schema handling aligned with the current Hibernate `ddl-auto=update` development flow.
- Add CI pipeline for tests, build, and SonarQube scan.
