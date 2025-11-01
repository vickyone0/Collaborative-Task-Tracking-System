# Quick Test Reference Card

## 🔐 Authentication (No Auth Required)
```
POST /api/auth/register
POST /api/auth/login
POST /api/auth/logout  (requires token)
```

## 👤 User
```
GET  /api/users/profile           (requires token)
PUT  /api/users/profile           (requires token)
```

## 📋 Tasks (All require token)
```
POST   /api/tasks
GET    /api/tasks                 (?status=OPEN&search=term&sortBy=title)
GET    /api/tasks/{id}
PUT    /api/tasks/{id}
PATCH  /api/tasks/{id}/status
DELETE /api/tasks/{id}
GET    /api/tasks/team/{teamId}
```

## 👥 Teams (All require token)
```
POST   /api/teams
GET    /api/teams
GET    /api/teams/{id}
POST   /api/teams/{id}/join
POST   /api/teams/{id}/members
DELETE /api/teams/{id}/members/{userId}
```

## 💬 Comments (All require token)
```
POST   /api/tasks/{taskId}/comments
GET    /api/tasks/{taskId}/comments
DELETE /api/tasks/{taskId}/comments/{commentId}
```

## 📎 Attachments (All require token)
```
POST   /api/tasks/{taskId}/attachments        (form-data: file)
GET    /api/tasks/{taskId}/attachments
DELETE /api/tasks/{taskId}/attachments/{attachmentId}
```

## 🤖 AI (All require token)
```
POST /api/ai/generate-description
POST /api/ai/generate-summary
```

---

## 🎯 Quick Test Sequence

1. `POST /api/auth/register` → Save token
2. `GET /api/users/profile` → Verify user
3. `POST /api/teams` → Create team (save team_id)
4. `POST /api/tasks` → Create task (save task_id)
5. `PATCH /api/tasks/{task_id}/status` → Update status
6. `POST /api/tasks/{task_id}/comments` → Add comment
7. `POST /api/tasks/{task_id}/attachments` → Upload file

---

## 📦 Request Examples

### Register
```json
POST /api/auth/register
{
  "username": "testuser",
  "email": "test@example.com",
  "password": "password123",
  "fullName": "Test User"
}
```

### Create Task
```json
POST /api/tasks
{
  "title": "Test Task",
  "description": "Test description",
  "dueDate": "2024-12-31T23:59:59"
}
```

### Update Status
```json
PATCH /api/tasks/1/status
{
  "status": "IN_PROGRESS"
}
```

### Add Comment
```json
POST /api/tasks/1/comments
{
  "content": "This is a comment"
}
```

---

**Full details:** See `API_ENDPOINTS_TESTING.md`

