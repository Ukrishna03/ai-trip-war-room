# AI Trip War Room - Architecture

## 1. Overview

AI Trip War Room is developed as a modular monolithic backend application using Java and Spring Boot.

The application brings together trip management, collaboration, itinerary planning, expense tracking, analytics and AI-powered travel assistance.

All backend modules run within one Spring Boot application and use a shared PostgreSQL database.

## 2. Technology Architecture

| Component | Technology |
|---|---|
| Backend | Java, Spring Boot |
| API Layer | Spring WebFlux |
| Database | PostgreSQL |
| Database Access | Spring Data R2DBC |
| Authentication | Spring Security, JWT |
| Password Security | BCrypt |
| Real-time Communication | WebSocket |
| AI Integration | Ollama, Qwen 2.5 3B |
| Testing | JUnit, Mockito, Reactor Test |
| Build | Maven |

## 3. Application Structure

The project is organized into modules based on their responsibilities.

### Controller Layer

Handles incoming HTTP requests and returns API responses.

Examples:
- UserController
- TripRoomController
- TripPollController
- TripBudgetController
- TripAnalyticsController
- ConciergeController

### Service Layer

Contains the application's business logic.

Examples:
- UserService
- TripRoomService
- TripPollService
- TripBudgetService
- TripAnalyticsService
- TravelKnowledgeService

### Repository Layer

Handles database operations using Spring Data R2DBC and reactive repositories.

### Entity Layer

Contains Java classes representing database tables, including users, trip rooms, members, invitations, activities, messages, polls, budgets and expenses.

### Security Layer

Handles JWT token generation and validation, password encoding, endpoint authentication and WebSocket token validation.

### AI Layer

Contains the components responsible for loading travel knowledge, retrieving relevant information, building prompts and communicating with the local AI model.

### WebSocket Layer

Handles real-time trip-room communication and connection presence.

## 4. High-Level Request Flow

A typical REST API request follows this flow:

1. The client sends an HTTP request.
2. Spring Security checks authentication and authorization.
3. The controller receives the request.
4. The service layer executes the business logic.
5. The repository interacts with PostgreSQL when database access is required.
6. The controller returns the response to the client.

## 5. Authentication Flow

1. A user registers with their name, email and password.
2. The password is encoded using BCrypt.
3. The user information is stored in PostgreSQL.
4. During login, the submitted password is checked against the stored BCrypt hash.
5. After successful authentication, a JWT is generated.
6. The client sends the JWT as a Bearer token when accessing protected endpoints.
7. Spring Security validates the token before allowing access.

JWT tokens are configured with a one-hour expiration period.

## 6. AI Concierge Architecture

The AI Concierge uses a Retrieval-Augmented Generation approach.

The process works as follows:

1. Travel information is maintained in a prepared local dataset.
2. The knowledge loader reads the dataset.
3. The retriever searches for information relevant to the user's question.
4. Relevant information is added to the prompt as context.
5. The prompt is sent to the locally running Ollama model.
6. The generated response is returned to the client.

The intention is to keep recommendations grounded in the available travel information rather than inventing venue details or prices.

## 7. Real-Time Communication

WebSocket communication is used for collaborative trip-room features.

The WebSocket implementation includes:
- JWT validation during connection establishment
- Origin validation
- Trip membership checks
- Room-based communication
- Connection tracking
- Join and leave presence events

## 8. Database Architecture

PostgreSQL is the primary database.

The database contains tables for:

- Users
- Trip rooms
- Trip room members
- Invitations
- Itinerary activities
- Chat messages
- Polls
- Poll options
- Poll votes
- Trip budgets
- Expenses
- Expense splits

Indexes are added to frequently queried columns to support common application operations.

## 9. Testing

The project includes automated tests for selected analytics DTOs, analytics service functionality and WebSocket token validation, along with an application context test.

The latest recorded Maven test execution completed with eight tests and no failures or errors.

Additional API and integration verification is ongoing.

## 10. Future Enhancements

- Frontend application
- Refresh-token implementation
- Expanded integration testing
- Production deployment
- Additional travel knowledge sources

---

**Project:** AI Trip War Room  
**Architecture:** Modular Monolithic Backend  
**Primary Database:** PostgreSQL  
**AI Runtime:** Local Ollama Model