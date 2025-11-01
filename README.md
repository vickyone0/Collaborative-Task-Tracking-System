# Collaborative Task Tracking System.

A comprehensive RESTful API for managing tasks, teams, and collaboration features with JWT authentication, real-time notifications, and AI-powered task generation.

## Features

### User Authentication & Management
- ✅ Secure user registration and login
- ✅ JWT-based session management
- ✅ Password hashing with BCrypt
- ✅ User profile management

### Task Management
- ✅ CRUD operations for tasks
- ✅ Task status tracking (OPEN, IN_PROGRESS, COMPLETED, CANCELLED)
- ✅ Task filtering by status
- ✅ Task searching by title/description
- ✅ Task sorting (by title, due date, status)
- ✅ Task assignment to team members
- ✅ Due date management

### Team/Project Collaboration
- ✅ Create and join teams/projects
- ✅ Team member management
- ✅ Task assignment within teams
- ✅ Comments on tasks
- ✅ File attachments for tasks

### Real-time Features
- ✅ WebSocket-based notifications
- ✅ Real-time updates for task assignments
- ✅ Real-time notifications for task updates and comments

### AI Integration (Optional)
- ✅ AI-powered task description generation
- ✅ Task summary generation

## Prerequisites

Before running this project, ensure you have:

1. **Java 21 JDK** - Install JDK 21 or higher
2. **PostgreSQL Database** - Install and configure PostgreSQL
3. **Maven** (optional) - Project includes Maven Wrapper

## Setup Instructions

### 1. Database Setup

Create a PostgreSQL database:

```bash
# Connect to PostgreSQL
sudo -u postgres psql

# Create database
CREATE DATABASE task_tracking_db;

# Create user (optional)
CREATE USER postgres WITH PASSWORD 'postgres';
GRANT ALL PRIVILEGES ON DATABASE task_tracking_db TO postgres;
```

### 2. Configure Application

Update `src/main/resources/application.properties` with your database credentials:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/task_tracking_db
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### 3. JWT Secret Key

Update the JWT secret in `application.properties`:

```properties
jwt.secret=your-very-long-random-secret-key-at-least-256-bits
```

### 4. AI Configuration (Optional)

To enable AI features, add your API key in `application.properties`:

```properties
ai.api.key=your-openai-api-key
```

## Running the Application

### Using Maven Wrapper

```bash
cd /home/vi/airtribe/Collaborative-Task-Tracking-System
./mvnw clean install
./mvnw spring-boot:run
```

### Using Java directly

```bash
./mvnw clean package
java -jar target/Collaborative-Task-Tracking-System-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register a new user
- `POST /api/auth/login` - Login and get JWT token
- `POST /api/auth/logout` - Logout (client-side token removal)

### User Management
- `GET /api/users/profile` - Get current user profile
- `PUT /api/users/profile` - Update user profile

### Tasks
- `POST /api/tasks` - Create a new task
- `GET /api/tasks` - Get all tasks (with optional filters: status, search, sortBy, sortOrder)
- `GET /api/tasks/{id}` - Get task by ID
- `PUT /api/tasks/{id}` - Update task
- `PATCH /api/tasks/{id}/status` - Update task status
- `DELETE /api/tasks/{id}` - Delete task
- `GET /api/tasks/team/{teamId}` - Get tasks for a team

### Teams
- `POST /api/teams` - Create a new team
- `GET /api/teams` - Get user's teams
- `GET /api/teams/{id}` - Get team by ID
- `POST /api/teams/{id}/join` - Join a team
- `POST /api/teams/{id}/members` - Add member to team
- `DELETE /api/teams/{id}/members/{userId}` - Remove member from team

### Comments
- `POST /api/tasks/{taskId}/comments` - Add comment to task
- `GET /api/tasks/{taskId}/comments` - Get task comments
- `DELETE /api/tasks/{taskId}/comments/{commentId}` - Delete comment

### Attachments
- `POST /api/tasks/{taskId}/attachments` - Upload attachment
- `GET /api/tasks/{taskId}/attachments` - Get task attachments
- `DELETE /api/tasks/{taskId}/attachments/{attachmentId}` - Delete attachment

### AI (Optional)
- `POST /api/ai/generate-description` - Generate task description
- `POST /api/ai/generate-summary` - Generate task summary

## Authentication

All endpoints (except `/api/auth/**`) require JWT authentication. Include the token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

## WebSocket Notifications

Connect to WebSocket endpoint:
```
ws://localhost:8080/ws
```

Subscribe to user notifications:
```
/topic/user/{userId}
```

## Example API Usage

### Register User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123",
    "fullName": "John Doe"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }'
```

### Create Task (with JWT token)
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d '{
    "title": "Implement user authentication",
    "description": "Add JWT-based authentication",
    "dueDate": "2024-12-31T23:59:59"
  }'
```

## Project Structure

```
src/
├── main/
│   ├── java/com/example/Collaborative_Task_Tracking_System/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── exception/       # Exception handlers
│   │   ├── model/           # JPA entities
│   │   ├── repository/      # Data repositories
│   │   ├── security/        # Security configuration
│   │   ├── service/         # Business logic
│   │   └── util/            # Utility classes
│   └── resources/
│       └── application.properties
```

## Technologies Used

- Spring Boot 3.5.7
- Spring Security
- Spring Data JPA
- PostgreSQL
- JWT (jjwt 0.12.3)
- WebSocket (STOMP)
- Maven

## Notes

- File attachments are stored in the `uploads/` directory (make sure this directory exists or is writable)
- JWT tokens expire after 24 hours by default (configurable in application.properties)
- The AI service requires an OpenAI API key (optional feature)

## License

This project is for educational purposes.

