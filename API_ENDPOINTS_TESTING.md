# Complete API Endpoints Testing Guide

All endpoints with example requests and responses for Postman testing.

## Base URL
```
http://localhost:8080
```

---

## 🔐 Authentication Endpoints

### 1. Register User
**POST** `/api/auth/register`

**Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "fullName": "John Doe"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com"
}
```

**Postman Test Script:**
```javascript
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    pm.environment.set("jwt_token", jsonData.token);
    pm.environment.set("user_id", jsonData.userId);
}
```

---

### 2. Login
**POST** `/api/auth/login`

**Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "username": "john_doe",
  "password": "password123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com"
}
```

**Postman Test Script:**
```javascript
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    pm.environment.set("jwt_token", jsonData.token);
    pm.environment.set("user_id", jsonData.userId);
}
```

---

### 3. Logout
**POST** `/api/auth/logout`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**Response (200 OK):**
```json
{
  "message": "Logged out successfully"
}
```

---

## 👤 User Endpoints

### 4. Get User Profile
**GET** `/api/users/profile`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**Response (200 OK):**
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

### 5. Update User Profile
**PUT** `/api/users/profile`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
Content-Type: application/json
```

**Request Body:**
```json
{
  "fullName": "John Doe Updated",
  "email": "john.updated@example.com"
}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john.updated@example.com",
  "fullName": "John Doe Updated",
  "createdAt": "2024-01-01T10:00:00"
}
```

---

## 📋 Task Endpoints

### 6. Create Task
**POST** `/api/tasks`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
Content-Type: application/json
```

**Request Body:**
```json
{
  "title": "Complete authentication module",
  "description": "Implement JWT-based authentication with refresh tokens",
  "dueDate": "2024-12-31T23:59:59",
  "assigneeId": 2,
  "teamId": 1
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "title": "Complete authentication module",
  "description": "Implement JWT-based authentication with refresh tokens",
  "status": "OPEN",
  "dueDate": "2024-12-31T23:59:59",
  "createdAt": "2024-01-01T10:00:00",
  "updatedAt": "2024-01-01T10:00:00",
  "creator": {
    "id": 1,
    "username": "john_doe"
  },
  "assignee": {
    "id": 2,
    "username": "jane_doe"
  },
  "team": {
    "id": 1,
    "name": "Development Team"
  }
}
```

**Postman Test Script:**
```javascript
if (pm.response.code === 201) {
    var jsonData = pm.response.json();
    pm.environment.set("task_id", jsonData.id);
}
```

---

### 7. Get All Tasks
**GET** `/api/tasks`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**Query Parameters (Optional):**
- `status`: `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`
- `search`: Search term for title/description
- `sortBy`: `title`, `dueDate`, `status`, `createdAt`
- `sortOrder`: `asc` or `desc`

**Examples:**
- `GET /api/tasks`
- `GET /api/tasks?status=OPEN`
- `GET /api/tasks?search=authentication`
- `GET /api/tasks?sortBy=dueDate&sortOrder=asc`
- `GET /api/tasks?status=OPEN&sortBy=title&sortOrder=desc`

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "title": "Complete authentication module",
    "description": "Implement JWT-based authentication",
    "status": "OPEN",
    "dueDate": "2024-12-31T23:59:59",
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00",
    "creator": {
      "id": 1,
      "username": "john_doe"
    },
    "assignee": {
      "id": 2,
      "username": "jane_doe"
    }
  }
]
```

---

### 8. Get Task by ID
**GET** `/api/tasks/{id}`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**URL Example:** `/api/tasks/1`

**Response (200 OK):**
```json
{
  "id": 1,
  "title": "Complete authentication module",
  "description": "Implement JWT-based authentication",
  "status": "OPEN",
  "dueDate": "2024-12-31T23:59:59",
  "createdAt": "2024-01-01T10:00:00",
  "updatedAt": "2024-01-01T10:00:00",
  "creator": {
    "id": 1,
    "username": "john_doe"
  },
  "assignee": {
    "id": 2,
    "username": "jane_doe"
  },
  "team": {
    "id": 1,
    "name": "Development Team"
  }
}
```

---

### 9. Update Task
**PUT** `/api/tasks/{id}`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
Content-Type: application/json
```

**URL Example:** `/api/tasks/1`

**Request Body:**
```json
{
  "title": "Complete authentication module - UPDATED",
  "description": "Updated description with more details",
  "dueDate": "2024-12-25T23:59:59",
  "assigneeId": 3
}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "title": "Complete authentication module - UPDATED",
  "description": "Updated description with more details",
  "status": "OPEN",
  "dueDate": "2024-12-25T23:59:59",
  "createdAt": "2024-01-01T10:00:00",
  "updatedAt": "2024-01-01T11:00:00",
  "creator": {
    "id": 1,
    "username": "john_doe"
  },
  "assignee": {
    "id": 3,
    "username": "bob_smith"
  }
}
```

---

### 10. Update Task Status
**PATCH** `/api/tasks/{id}/status`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
Content-Type: application/json
```

**URL Example:** `/api/tasks/1/status`

**Request Body:**
```json
{
  "status": "IN_PROGRESS"
}
```

**Valid Status Values:**
- `OPEN`
- `IN_PROGRESS`
- `COMPLETED`
- `CANCELLED`

**Response (200 OK):**
```json
{
  "id": 1,
  "title": "Complete authentication module",
  "description": "Implement JWT-based authentication",
  "status": "IN_PROGRESS",
  "dueDate": "2024-12-31T23:59:59",
  "createdAt": "2024-01-01T10:00:00",
  "updatedAt": "2024-01-01T11:00:00",
  "creator": {
    "id": 1,
    "username": "john_doe"
  },
  "assignee": {
    "id": 2,
    "username": "jane_doe"
  }
}
```

---

### 11. Delete Task
**DELETE** `/api/tasks/{id}`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**URL Example:** `/api/tasks/1`

**Response (200 OK):**
```json
{
  "message": "Task deleted successfully"
}
```

---

### 12. Get Team Tasks
**GET** `/api/tasks/team/{teamId}`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**URL Example:** `/api/tasks/team/1`

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "title": "Complete authentication module",
    "description": "Implement JWT-based authentication",
    "status": "OPEN",
    "dueDate": "2024-12-31T23:59:59",
    "creator": {
      "id": 1,
      "username": "john_doe"
    },
    "assignee": {
      "id": 2,
      "username": "jane_doe"
    },
    "team": {
      "id": 1,
      "name": "Development Team"
    }
  }
]
```

---

## 👥 Team Endpoints

### 13. Create Team
**POST** `/api/teams`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "Development Team",
  "description": "Backend development team working on API"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "name": "Development Team",
  "description": "Backend development team working on API",
  "createdAt": "2024-01-01T10:00:00",
  "owner": {
    "id": 1,
    "username": "john_doe"
  },
  "memberCount": 1,
  "members": [
    {
      "id": 1,
      "username": "john_doe",
      "email": "john@example.com"
    }
  ]
}
```

**Postman Test Script:**
```javascript
if (pm.response.code === 201) {
    var jsonData = pm.response.json();
    pm.environment.set("team_id", jsonData.id);
}
```

---

### 14. Get My Teams
**GET** `/api/teams`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "Development Team",
    "description": "Backend development team",
    "createdAt": "2024-01-01T10:00:00",
    "owner": {
      "id": 1,
      "username": "john_doe"
    },
    "memberCount": 3,
    "members": [
      {
        "id": 1,
        "username": "john_doe",
        "email": "john@example.com"
      },
      {
        "id": 2,
        "username": "jane_doe",
        "email": "jane@example.com"
      }
    ]
  }
]
```

---

### 15. Get Team by ID
**GET** `/api/teams/{id}`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**URL Example:** `/api/teams/1`

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "Development Team",
  "description": "Backend development team",
  "createdAt": "2024-01-01T10:00:00",
  "owner": {
    "id": 1,
    "username": "john_doe"
  },
  "memberCount": 3,
  "members": [
    {
      "id": 1,
      "username": "john_doe",
      "email": "john@example.com"
    },
    {
      "id": 2,
      "username": "jane_doe",
      "email": "jane@example.com"
    }
  ]
}
```

---

### 16. Join Team
**POST** `/api/teams/{id}/join`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**URL Example:** `/api/teams/1/join`

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "Development Team",
  "description": "Backend development team",
  "createdAt": "2024-01-01T10:00:00",
  "owner": {
    "id": 1,
    "username": "john_doe"
  },
  "memberCount": 4,
  "members": [
    {
      "id": 1,
      "username": "john_doe",
      "email": "john@example.com"
    },
    {
      "id": 2,
      "username": "jane_doe",
      "email": "jane@example.com"
    },
    {
      "id": 3,
      "username": "bob_smith",
      "email": "bob@example.com"
    },
    {
      "id": 4,
      "username": "current_user",
      "email": "current@example.com"
    }
  ]
}
```

---

### 17. Add Member to Team
**POST** `/api/teams/{id}/members`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
Content-Type: application/json
```

**URL Example:** `/api/teams/1/members`

**Request Body:**
```json
{
  "userId": 2
}
```

**Response (200 OK):**
```json
{
  "message": "Member added successfully"
}
```

---

### 18. Remove Member from Team
**DELETE** `/api/teams/{id}/members/{userId}`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**URL Example:** `/api/teams/1/members/2`

**Response (200 OK):**
```json
{
  "message": "Member removed successfully"
}
```

---

## 💬 Comment Endpoints

### 19. Add Comment to Task
**POST** `/api/tasks/{taskId}/comments`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
Content-Type: application/json
```

**URL Example:** `/api/tasks/1/comments`

**Request Body:**
```json
{
  "content": "This task looks good! Starting work on it now."
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "content": "This task looks good! Starting work on it now.",
  "createdAt": "2024-01-01T11:00:00",
  "updatedAt": "2024-01-01T11:00:00",
  "user": {
    "id": 1,
    "username": "john_doe"
  }
}
```

---

### 20. Get Task Comments
**GET** `/api/tasks/{taskId}/comments`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**URL Example:** `/api/tasks/1/comments`

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "content": "This task looks good! Starting work on it now.",
    "createdAt": "2024-01-01T11:00:00",
    "updatedAt": "2024-01-01T11:00:00",
    "user": {
      "id": 1,
      "username": "john_doe"
    }
  },
  {
    "id": 2,
    "content": "Great progress! Keep it up.",
    "createdAt": "2024-01-01T12:00:00",
    "updatedAt": "2024-01-01T12:00:00",
    "user": {
      "id": 2,
      "username": "jane_doe"
    }
  }
]
```

---

### 21. Delete Comment
**DELETE** `/api/tasks/{taskId}/comments/{commentId}`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**URL Example:** `/api/tasks/1/comments/1`

**Response (200 OK):**
```json
{
  "message": "Comment deleted successfully"
}
```

---

## 📎 Attachment Endpoints

### 22. Upload Attachment
**POST** `/api/tasks/{taskId}/attachments`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**URL Example:** `/api/tasks/1/attachments`

**Body:**
- Type: `form-data`
- Key: `file` (Type: File)
- Value: Select a file from your computer

**Postman Setup:**
1. Go to **Body** tab
2. Select **form-data**
3. Add key: `file`
4. Change type to **File** (dropdown on right)
5. Click **Select Files** and choose a file

**Response (201 Created):**
```json
{
  "id": 1,
  "fileName": "document.pdf",
  "filePath": "uploads/uuid-generated-filename.pdf",
  "fileType": "application/pdf",
  "fileSize": 12345,
  "createdAt": "2024-01-01T11:00:00",
  "uploadedBy": {
    "id": 1,
    "username": "john_doe"
  }
}
```

---

### 23. Get Task Attachments
**GET** `/api/tasks/{taskId}/attachments`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**URL Example:** `/api/tasks/1/attachments`

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "fileName": "document.pdf",
    "filePath": "uploads/uuid-generated-filename.pdf",
    "fileType": "application/pdf",
    "fileSize": 12345,
    "createdAt": "2024-01-01T11:00:00",
    "uploadedBy": {
      "id": 1,
      "username": "john_doe"
    }
  },
  {
    "id": 2,
    "fileName": "image.png",
    "filePath": "uploads/uuid-generated-filename.png",
    "fileType": "image/png",
    "fileSize": 54321,
    "createdAt": "2024-01-01T12:00:00",
    "uploadedBy": {
      "id": 2,
      "username": "jane_doe"
    }
  }
]
```

---

### 24. Delete Attachment
**DELETE** `/api/tasks/{taskId}/attachments/{attachmentId}`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**URL Example:** `/api/tasks/1/attachments/1`

**Response (200 OK):**
```json
{
  "message": "Attachment deleted successfully"
}
```

---

## 🤖 AI Endpoints (Optional)

### 25. Generate Task Description
**POST** `/api/ai/generate-description`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
Content-Type: application/json
```

**Request Body:**
```json
{
  "title": "Implement user authentication"
}
```

**Response (200 OK):**
```json
{
  "description": "AI Generated: Implement user authentication - Please refer to project documentation for details."
}
```

**Note:** Requires `ai.api.key` to be configured in `application.properties` for full functionality.

---

### 26. Generate Task Summary
**POST** `/api/ai/generate-summary`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
Content-Type: application/json
```

**Request Body:**
```json
{
  "title": "Complete authentication module",
  "description": "Implement JWT-based authentication with refresh tokens and secure password hashing"
}
```

**Response (200 OK):**
```json
{
  "summary": "Summary: Complete authentication module"
}
```

**Note:** Requires `ai.api.key` to be configured in `application.properties` for full functionality.

---

## 📊 Summary Table

| # | Method | Endpoint | Requires Auth | Description |
|---|--------|----------|---------------|-------------|
| 1 | POST | `/api/auth/register` | ❌ | Register new user |
| 2 | POST | `/api/auth/login` | ❌ | Login user |
| 3 | POST | `/api/auth/logout` | ✅ | Logout user |
| 4 | GET | `/api/users/profile` | ✅ | Get user profile |
| 5 | PUT | `/api/users/profile` | ✅ | Update user profile |
| 6 | POST | `/api/tasks` | ✅ | Create task |
| 7 | GET | `/api/tasks` | ✅ | Get all tasks (with filters) |
| 8 | GET | `/api/tasks/{id}` | ✅ | Get task by ID |
| 9 | PUT | `/api/tasks/{id}` | ✅ | Update task |
| 10 | PATCH | `/api/tasks/{id}/status` | ✅ | Update task status |
| 11 | DELETE | `/api/tasks/{id}` | ✅ | Delete task |
| 12 | GET | `/api/tasks/team/{teamId}` | ✅ | Get team tasks |
| 13 | POST | `/api/teams` | ✅ | Create team |
| 14 | GET | `/api/teams` | ✅ | Get my teams |
| 15 | GET | `/api/teams/{id}` | ✅ | Get team by ID |
| 16 | POST | `/api/teams/{id}/join` | ✅ | Join team |
| 17 | POST | `/api/teams/{id}/members` | ✅ | Add member to team |
| 18 | DELETE | `/api/teams/{id}/members/{userId}` | ✅ | Remove member from team |
| 19 | POST | `/api/tasks/{taskId}/comments` | ✅ | Add comment |
| 20 | GET | `/api/tasks/{taskId}/comments` | ✅ | Get task comments |
| 21 | DELETE | `/api/tasks/{taskId}/comments/{commentId}` | ✅ | Delete comment |
| 22 | POST | `/api/tasks/{taskId}/attachments` | ✅ | Upload attachment |
| 23 | GET | `/api/tasks/{taskId}/attachments` | ✅ | Get task attachments |
| 24 | DELETE | `/api/tasks/{taskId}/attachments/{attachmentId}` | ✅ | Delete attachment |
| 25 | POST | `/api/ai/generate-description` | ✅ | Generate task description (AI) |
| 26 | POST | `/api/ai/generate-summary` | ✅ | Generate task summary (AI) |

---

## 🚀 Quick Testing Workflow

### Step-by-Step Test Flow:

1. **Register/Login** → Save `jwt_token` and `user_id`
2. **Create Team** → Save `team_id`
3. **Create Task** → Save `task_id`
4. **Update Task Status** → Change status to `IN_PROGRESS`
5. **Add Comment** → Add a comment to the task
6. **Upload Attachment** → Upload a file to the task
7. **Get All Tasks** → Verify all data is returned
8. **Join Team** → Join the created team with another user

### Testing Multiple Users:

1. **User 1**: Register → Create Team → Create Task
2. **User 2**: Register → Join Team → Get Tasks
3. **User 1**: Assign Task to User 2
4. **User 2**: Update Task Status → Add Comment

---

## ⚠️ Error Responses

### 400 Bad Request
```json
{
  "error": "Validation failed",
  "fieldErrors": {
    "username": "Username must be between 3 and 50 characters",
    "email": "Email should be valid"
  }
}
```

### 401 Unauthorized
```json
{
  "error": "Invalid username or password"
}
```

### 404 Not Found
```json
{
  "error": "Task not found"
}
```

### 500 Internal Server Error
```json
{
  "error": "An unexpected error occurred: Database connection failed"
}
```

---

## 📝 Postman Collection Variables

Set these in your Postman Environment:

- `base_url`: `http://localhost:8080`
- `jwt_token`: (auto-saved after login)
- `user_id`: (auto-saved after login)
- `task_id`: (auto-saved after creating task)
- `team_id`: (auto-saved after creating team)

Use `{{variable_name}}` in your requests!

