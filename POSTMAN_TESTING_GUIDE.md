# Postman Testing Guide

## Prerequisites
1. Start your Spring Boot application:
   ```bash
   ./mvnw spring-boot:run
   ```
2. Application should be running on: `http://localhost:8080`
3. Have Postman installed

## Step 1: Register a New User

### Request Setup:
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/auth/register`
- **Headers**: 
  - `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "fullName": "John Doe"
}
```

### Expected Response (200 OK):
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com"
}
```

### Save the Token:
Copy the `token` value - you'll need it for authenticated requests.

---

## Step 2: Login (Alternative to Registration)

### Request Setup:
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/auth/login`
- **Headers**: 
  - `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "username": "john_doe",
  "password": "password123"
}
```

### Expected Response:
Same as registration - returns JWT token.

---

## Step 3: Set Up Postman Environment Variables

1. Click **Environments** in Postman
2. Click **+** to create a new environment
3. Name it: `Task Tracking API`
4. Add variables:
   - `base_url`: `http://localhost:8080`
   - `jwt_token`: (leave empty, will be set automatically)

### Setup Script for Auto-Saving Token:
After login/register requests, add this script in the **Tests** tab:

```javascript
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    if (jsonData.token) {
        pm.environment.set("jwt_token", jsonData.token);
        pm.environment.set("user_id", jsonData.userId);
        console.log("Token saved:", jsonData.token);
    }
}
```

---

## Step 4: Get User Profile

### Request Setup:
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/users/profile`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`

### Expected Response:
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "fullName": "John Doe",
  "createdAt": "2024-01-01T10:00:00"
}
```

---

## Step 5: Update User Profile

### Request Setup:
- **Method**: `PUT`
- **URL**: `http://localhost:8080/api/users/profile`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`
  - `Content-Type: application/json`
- **Body**:
```json
{
  "fullName": "John Doe Updated",
  "email": "john.updated@example.com"
}
```

---

## Step 6: Create a Task

### Request Setup:
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/tasks`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`
  - `Content-Type: application/json`
- **Body**:
```json
{
  "title": "Complete authentication module",
  "description": "Implement JWT-based authentication with refresh tokens",
  "dueDate": "2024-12-31T23:59:59"
}
```

### Expected Response (201 Created):
```json
{
  "id": 1,
  "title": "Complete authentication module",
  "description": "Implement JWT-based authentication with refresh tokens",
  "status": "OPEN",
  "dueDate": "2024-12-31T23:59:59",
  "creator": {
    "id": 1,
    "username": "john_doe"
  }
}
```

---

## Step 7: Get All Tasks

### Request Setup:
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/tasks`

### Query Parameters (Optional):
- `status`: `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`
- `search`: Search term for title/description
- `sortBy`: `title`, `dueDate`, `status`, `createdAt`
- `sortOrder`: `asc` or `desc`

### Examples:
- Get all tasks: `http://localhost:8080/api/tasks`
- Filter by status: `http://localhost:8080/api/tasks?status=OPEN`
- Search tasks: `http://localhost:8080/api/tasks?search=authentication`
- Sort by due date: `http://localhost:8080/api/tasks?sortBy=dueDate&sortOrder=asc`

### Expected Response:
```json
[
  {
    "id": 1,
    "title": "Complete authentication module",
    "description": "...",
    "status": "OPEN",
    "dueDate": "2024-12-31T23:59:59",
    "creator": {...},
    "assignee": null
  }
]
```

---

## Step 8: Get Task by ID

### Request Setup:
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/tasks/1`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`

---

## Step 9: Update Task

### Request Setup:
- **Method**: `PUT`
- **URL**: `http://localhost:8080/api/tasks/1`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`
  - `Content-Type: application/json`
- **Body**:
```json
{
  "title": "Complete authentication module - UPDATED",
  "description": "Updated description",
  "dueDate": "2024-12-25T23:59:59",
  "assigneeId": 2
}
```

---

## Step 10: Update Task Status

### Request Setup:
- **Method**: `PATCH`
- **URL**: `http://localhost:8080/api/tasks/1/status`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`
  - `Content-Type: application/json`
- **Body**:
```json
{
  "status": "IN_PROGRESS"
}
```

**Valid status values**: `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`

---

## Step 11: Create a Team

### Request Setup:
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/teams`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`
  - `Content-Type: application/json`
- **Body**:
```json
{
  "name": "Development Team",
  "description": "Backend development team"
}
```

---

## Step 12: Get My Teams

### Request Setup:
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/teams`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`

---

## Step 13: Join a Team

### Request Setup:
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/teams/1/join`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`

---

## Step 14: Add Comment to Task

### Request Setup:
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/tasks/1/comments`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`
  - `Content-Type: application/json`
- **Body**:
```json
{
  "content": "This task looks good! Starting work on it now."
}
```

---

## Step 15: Get Task Comments

### Request Setup:
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/tasks/1/comments`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`

---

## Step 16: Upload File Attachment

### Request Setup:
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/tasks/1/attachments`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`
  - (Remove Content-Type - Postman will set it automatically for multipart)
- **Body**: 
  - Select `form-data`
  - Add key: `file` (type: File)
  - Select a file to upload

---

## Step 17: Get Task Attachments

### Request Setup:
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/tasks/1/attachments`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`

---

## Step 18: Delete Task

### Request Setup:
- **Method**: `DELETE`
- **URL**: `http://localhost:8080/api/tasks/1`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`

---

## Step 19: AI - Generate Task Description (Optional)

### Request Setup:
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/ai/generate-description`
- **Headers**: 
  - `Authorization: Bearer {{jwt_token}}`
  - `Content-Type: application/json`
- **Body**:
```json
{
  "title": "Implement user authentication"
}
```

---

## Postman Collection Setup

### Create a Collection:
1. Click **Collections** → **New Collection**
2. Name it: "Task Tracking API"
3. Add all requests above to this collection

### Collection Variables:
- `base_url`: `http://localhost:8080`
- `jwt_token`: (will be set automatically)

### Pre-request Script (for the Collection):
```javascript
// Auto-set base URL if not set
if (!pm.environment.get("base_url")) {
    pm.environment.set("base_url", "http://localhost:8080");
}
```

---

## Common Issues & Solutions

### 1. 401 Unauthorized
- **Problem**: Missing or invalid JWT token
- **Solution**: Re-login and update the token

### 2. 403 Forbidden
- **Problem**: Token expired or insufficient permissions
- **Solution**: Login again to get a new token

### 3. 400 Bad Request
- **Problem**: Invalid request body or validation errors
- **Solution**: Check the error message in response body

### 4. 500 Internal Server Error
- **Problem**: Database connection or server error
- **Solution**: Check if PostgreSQL is running and database exists

---

## Quick Test Flow

1. **Register User** → Save token
2. **Get Profile** → Verify user data
3. **Create Task** → Save task ID
4. **Get Tasks** → Verify task appears
5. **Update Task Status** → Change to IN_PROGRESS
6. **Add Comment** → Add a comment to task
7. **Create Team** → Save team ID
8. **Join Team** → Join the created team

---

## Testing with Multiple Users

1. Register User 1 → Save token as `jwt_token_user1`
2. Register User 2 → Save token as `jwt_token_user2`
3. Create task with User 1
4. Assign task to User 2 (use User 2's ID)
5. Login as User 2 and verify task appears

---

## Postman Environment Setup (Detailed)

1. **Create Environment**: Click "Environments" → "+"
2. **Set Variables**:
   ```
   base_url = http://localhost:8080
   jwt_token = (empty initially)
   user_id = (empty initially)
   task_id = (empty initially)
   team_id = (empty initially)
   ```

3. **Add Auto-Save Script** to Login/Register requests (Tests tab):
```javascript
var jsonData = pm.response.json();
if (jsonData.token) {
    pm.environment.set("jwt_token", jsonData.token);
    pm.environment.set("user_id", jsonData.userId);
}
```

4. **Add Auto-Save Script** to Create Task (Tests tab):
```javascript
if (pm.response.code === 201) {
    var jsonData = pm.response.json();
    pm.environment.set("task_id", jsonData.id);
}
```

5. **Add Auto-Save Script** to Create Team (Tests tab):
```javascript
if (pm.response.code === 201) {
    var jsonData = pm.response.json();
    pm.environment.set("team_id", jsonData.id);
}
```

Now you can use `{{jwt_token}}`, `{{task_id}}`, `{{team_id}}` in your URLs!

