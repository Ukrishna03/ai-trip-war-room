# AI Trip War Room

AI Trip War Room is a collaborative trip-planning backend developed using Java and Spring Boot. The idea behind this project is to make group trip planning easier by bringing itinerary management, group communication, expense tracking and AI-powered travel suggestions into one application.

I built this project to explore how different backend technologies work together in a real-world application, especially Spring Boot, PostgreSQL, reactive programming, WebSockets and AI integration.

## Technologies Used

- Java 17
- Spring Boot
- Spring WebFlux
- Spring Data R2DBC
- PostgreSQL
- Spring Security
- JWT Authentication
- BCrypt
- WebSockets
- Ollama (Qwen 2.5 3B)
- Maven
- JUnit, Mockito and Reactor Test
- Postman

## Features

### User Authentication
- User registration and login
- Password encryption using BCrypt
- JWT-based authentication
- Role-based access for trip members

### Trip Management
- Create, update and manage trip rooms
- Add destinations and travel dates
- Invite other users to join a trip
- Manage member roles and permissions

### Itinerary Management
- Add activities to a trip
- View, update and delete planned activities
- Restrict editing based on member roles

### Group Chat
- Room-based messaging
- WebSocket integration for real-time communication
- Chat history and member presence tracking

### Polls and Voting
- Create polls for group decisions
- Allow members to vote
- View poll results and close polls

### Budget and Expenses
- Set a budget for a trip
- Add and track expenses
- Calculate expense splits between members
- View spending summaries and member balances

### AI Travel Concierge
- Integrated a locally running Ollama model
- Uses Retrieval-Augmented Generation (RAG) to provide context-based responses
- Retrieves information from a prepared travel dataset
- Supports travel suggestions based on preferences and constraints

### Itinerary Conflict Detection
- Check for overlapping activities
- Validate activity timings
- Identify insufficient travel gaps between activities

### Trip Analytics
- View trip-level statistics
- Track overall spending
- View individual member contributions

## How the Project Works

The application follows a modular monolithic architecture. It is organized into separate packages for controllers, services, repositories, entities, security, AI functionality and WebSocket communication.

Spring Boot handles the backend APIs, while PostgreSQL stores the application data. Spring Data R2DBC is used for reactive database operations.

For AI features, the application uses a locally running Ollama model. A prepared travel dataset provides the information used by the retrieval component before generating responses.

## Project Setup

Make sure the following are installed:

- Java 17 or a compatible JDK
- PostgreSQL
- Maven
- Ollama
- Postman (for API testing)

### Database Configuration

Create a PostgreSQL database named:

```sql
CREATE DATABASE trip_war_room;
```

Update the database connection details in:

`src/main/resources/application.properties`

Configure the following environment variables before running the application:

- `DB_PASSWORD` - PostgreSQL database password
- `TRIP_JWT_SECRET` - Secret used for JWT signing (at least 32 characters)
- `TRIP_ALLOWED_ORIGINS` - Allowed frontend origin for WebSocket connections

Do not store actual passwords, secret keys or credentials in the source code.

### AI Model Setup

Install Ollama and download the model:

```bash
ollama pull qwen2.5:3b
```

Make sure Ollama is running before using the AI features.

## Run the Application

Clone the repository and open the project in Eclipse or another Java IDE.

On Windows, run:

```powershell
.\mvnw.cmd spring-boot:run
```

On Linux or macOS, run:

```bash
./mvnw spring-boot:run
```

The application starts at:

`http://localhost:8080`

## Testing

Automated tests are available in:

`src/test/java`

The latest recorded Maven test execution completed with:

- 8 tests executed
- 0 failures
- 0 errors

Postman testing is being carried out separately. Some authenticated API workflows are still awaiting final verification.

## API Endpoints

A few of the main endpoints are listed below:

| Functionality | Method | Endpoint |
|---|---|---|
| Register | POST | `/api/users/register` |
| Login | POST | `/api/users/login` |
| User profile | GET | `/api/users/profile` |
| Create trip | POST | `/api/trips/rooms` |
| Get all trips | GET | `/api/trips/rooms` |
| Get trip details | GET | `/api/trips/rooms/{roomId}` |
| Update trip | PUT | `/api/trips/rooms/{roomId}` |
| AI Concierge | POST | `/api/ai/concierge/search` |

Other endpoints are available for invitations, itinerary activities, chat, polls, expenses, analytics and recommendations.

## Future Improvements

Some improvements I would like to work on next:

- Build a frontend for the application
- Add a refresh-token mechanism
- Expand automated and integration testing
- Improve the travel knowledge dataset
- Deploy the application to a production environment

## About the Project

AI Trip War Room is an independent backend development project created to practise and demonstrate Java backend development, database design, API development, security and AI integration.

Built with Java, Spring Boot and PostgreSQL.