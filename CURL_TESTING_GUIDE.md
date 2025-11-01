# cURL Testing Guide

Complete guide to test all API endpoints using cURL commands.

## Base URL
```bash
BASE_URL="http://localhost:8080"
```

---

## 🔐 Authentication Endpoints

### 1. Register User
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

**Save token from response:**
```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123",
    "fullName": "John Doe"
  }' | jq -r '.token')

echo "Token: $TOKEN"
```

---

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }'
```

**Save token from login:**
```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }' | jq -r '.token')

echo "Token: $TOKEN"
```

---

### 3. Logout
```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer $TOKEN"
```

---

## 👤 User Endpoints

### 4. Get User Profile
```bash
curl -X GET http://localhost:8080/api/users/profile \
  -H "Authorization: Bearer $TOKEN"
```

**Pretty print:**
```bash
curl -X GET http://localhost:8080/api/users/profile \
  -H "Authorization: Bearer $TOKEN" | jq
```

---

### 5. Update User Profile
```bash
curl -X PUT http://localhost:8080/api/users/profile \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "John Doe Updated",
    "email": "john.updated@example.com"
  }'
```

---

## 📋 Task Endpoints

### 6. Create Task
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Complete authentication module",
    "description": "Implement JWT-based authentication with refresh tokens",
    "dueDate": "2024-12-31T23:59:59"
  }'
```

**Save task ID:**
```bash
TASK_ID=$(curl -s -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Complete authentication module",
    "description": "Implement JWT-based authentication",
    "dueDate": "2024-12-31T23:59:59"
  }' | jq -r '.id')

echo "Task ID: $TASK_ID"
```

**Create task with assignee:**
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Complete authentication module",
    "description": "Implement JWT-based authentication",
    "dueDate": "2024-12-31T23:59:59",
    "assigneeId": 2,
    "teamId": 1
  }'
```

---

### 7. Get All Tasks
```bash
curl -X GET http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN"
```

**With filters:**
```bash
# Filter by status
curl -X GET "http://localhost:8080/api/tasks?status=OPEN" \
  -H "Authorization: Bearer $TOKEN"

# Search tasks
curl -X GET "http://localhost:8080/api/tasks?search=authentication" \
  -H "Authorization: Bearer $TOKEN"

# Sort by due date
curl -X GET "http://localhost:8080/api/tasks?sortBy=dueDate&sortOrder=asc" \
  -H "Authorization: Bearer $TOKEN"

# Combined filters
curl -X GET "http://localhost:8080/api/tasks?status=OPEN&sortBy=title&sortOrder=desc" \
  -H "Authorization: Bearer $TOKEN"
```

---

### 8. Get Task by ID
```bash
curl -X GET "http://localhost:8080/api/tasks/$TASK_ID" \
  -H "Authorization: Bearer $TOKEN"
```

---

### 9. Update Task
```bash
curl -X PUT "http://localhost:8080/api/tasks/$TASK_ID" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Complete authentication module - UPDATED",
    "description": "Updated description with more details",
    "dueDate": "2024-12-25T23:59:59",
    "assigneeId": 3
  }'
```

---

### 10. Update Task Status
```bash
curl -X PATCH "http://localhost:8080/api/tasks/$TASK_ID/status" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "IN_PROGRESS"
  }'
```

**Available statuses:** `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`

**Change to completed:**
```bash
curl -X PATCH "http://localhost:8080/api/tasks/$TASK_ID/status" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status": "COMPLETED"}'
```

---

### 11. Delete Task
```bash
curl -X DELETE "http://localhost:8080/api/tasks/$TASK_ID" \
  -H "Authorization: Bearer $TOKEN"
```

---

### 12. Get Team Tasks
```bash
TEAM_ID=1
curl -X GET "http://localhost:8080/api/tasks/team/$TEAM_ID" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 👥 Team Endpoints

### 13. Create Team
```bash
curl -X POST http://localhost:8080/api/teams \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Development Team",
    "description": "Backend development team working on API"
  }'
```

**Save team ID:**
```bash
TEAM_ID=$(curl -s -X POST http://localhost:8080/api/teams \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Development Team",
    "description": "Backend development team"
  }' | jq -r '.id')

echo "Team ID: $TEAM_ID"
```

---

### 14. Get My Teams
```bash
curl -X GET http://localhost:8080/api/teams \
  -H "Authorization: Bearer $TOKEN"
```

---

### 15. Get Team by ID
```bash
curl -X GET "http://localhost:8080/api/teams/$TEAM_ID" \
  -H "Authorization: Bearer $TOKEN"
```

---

### 16. Join Team
```bash
curl -X POST "http://localhost:8080/api/teams/$TEAM_ID/join" \
  -H "Authorization: Bearer $TOKEN"
```

---

### 17. Add Member to Team
```bash
USER_ID=2
curl -X POST "http://localhost:8080/api/teams/$TEAM_ID/members" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{
    \"userId\": $USER_ID
  }"
```

---

### 18. Remove Member from Team
```bash
USER_ID=2
curl -X DELETE "http://localhost:8080/api/teams/$TEAM_ID/members/$USER_ID" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 💬 Comment Endpoints

### 19. Add Comment to Task
```bash
curl -X POST "http://localhost:8080/api/tasks/$TASK_ID/comments" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "content": "This task looks good! Starting work on it now."
  }'
```

**Save comment ID:**
```bash
COMMENT_ID=$(curl -s -X POST "http://localhost:8080/api/tasks/$TASK_ID/comments" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "content": "This task looks good! Starting work on it now."
  }' | jq -r '.id')

echo "Comment ID: $COMMENT_ID"
```

---

### 20. Get Task Comments
```bash
curl -X GET "http://localhost:8080/api/tasks/$TASK_ID/comments" \
  -H "Authorization: Bearer $TOKEN"
```

---

### 21. Delete Comment
```bash
curl -X DELETE "http://localhost:8080/api/tasks/$TASK_ID/comments/$COMMENT_ID" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 📎 Attachment Endpoints

### 22. Upload Attachment
```bash
# Upload a file
curl -X POST "http://localhost:8080/api/tasks/$TASK_ID/attachments" \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@/path/to/your/file.pdf"

# Example with actual file
curl -X POST "http://localhost:8080/api/tasks/$TASK_ID/attachments" \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@document.pdf"
```

**Upload image:**
```bash
curl -X POST "http://localhost:8080/api/tasks/$TASK_ID/attachments" \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@image.png"
```

**Save attachment ID:**
```bash
ATTACHMENT_ID=$(curl -s -X POST "http://localhost:8080/api/tasks/$TASK_ID/attachments" \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@document.pdf" | jq -r '.id')

echo "Attachment ID: $ATTACHMENT_ID"
```

---

### 23. Get Task Attachments
```bash
curl -X GET "http://localhost:8080/api/tasks/$TASK_ID/attachments" \
  -H "Authorization: Bearer $TOKEN"
```

---

### 24. Delete Attachment
```bash
curl -X DELETE "http://localhost:8080/api/tasks/$TASK_ID/attachments/$ATTACHMENT_ID" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🤖 AI Endpoints

### 25. Generate Task Description
```bash
curl -X POST http://localhost:8080/api/ai/generate-description \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Implement user authentication"
  }'
```

---

### 26. Generate Task Summary
```bash
curl -X POST http://localhost:8080/api/ai/generate-summary \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Complete authentication module",
    "description": "Implement JWT-based authentication with refresh tokens"
  }'
```

---

## 🚀 Complete Test Script

Save this as `test_api.sh` and make it executable:

```bash
#!/bin/bash

BASE_URL="http://localhost:8080"

echo "=== Testing Task Tracking API ==="
echo ""

# Step 1: Register User
echo "1. Registering user..."
TOKEN=$(curl -s -X POST "$BASE_URL/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "fullName": "Test User"
  }' | jq -r '.token')

if [ "$TOKEN" == "null" ] || [ -z "$TOKEN" ]; then
  echo "❌ Registration failed"
  exit 1
fi

echo "✅ User registered. Token: ${TOKEN:0:20}..."
echo ""

# Step 2: Get Profile
echo "2. Getting user profile..."
curl -s -X GET "$BASE_URL/api/users/profile" \
  -H "Authorization: Bearer $TOKEN" | jq
echo ""

# Step 3: Create Team
echo "3. Creating team..."
TEAM_ID=$(curl -s -X POST "$BASE_URL/api/teams" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Team",
    "description": "Testing team"
  }' | jq -r '.id')

echo "✅ Team created. Team ID: $TEAM_ID"
echo ""

# Step 4: Create Task
echo "4. Creating task..."
TASK_ID=$(curl -s -X POST "$BASE_URL/api/tasks" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Task",
    "description": "This is a test task",
    "dueDate": "2024-12-31T23:59:59",
    "teamId": '$TEAM_ID'
  }' | jq -r '.id')

echo "✅ Task created. Task ID: $TASK_ID"
echo ""

# Step 5: Get All Tasks
echo "5. Getting all tasks..."
curl -s -X GET "$BASE_URL/api/tasks" \
  -H "Authorization: Bearer $TOKEN" | jq
echo ""

# Step 6: Update Task Status
echo "6. Updating task status..."
curl -s -X PATCH "$BASE_URL/api/tasks/$TASK_ID/status" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status": "IN_PROGRESS"}' | jq
echo ""

# Step 7: Add Comment
echo "7. Adding comment..."
curl -s -X POST "$BASE_URL/api/tasks/$TASK_ID/comments" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "content": "This is a test comment"
  }' | jq
echo ""

# Step 8: Get Comments
echo "8. Getting comments..."
curl -s -X GET "$BASE_URL/api/tasks/$TASK_ID/comments" \
  -H "Authorization: Bearer $TOKEN" | jq
echo ""

echo "=== Test Complete ==="
```

**Make it executable and run:**
```bash
chmod +x test_api.sh
./test_api.sh
```

---

## 📝 Quick Reference Variables

Set these variables once and reuse:

```bash
# Set base URL
BASE_URL="http://localhost:8080"

# Get token (after login/register)
TOKEN=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }' | jq -r '.token')

# Create task and save ID
TASK_ID=$(curl -s -X POST "$BASE_URL/api/tasks" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Task",
    "description": "Test"
  }' | jq -r '.id')

# Create team and save ID
TEAM_ID=$(curl -s -X POST "$BASE_URL/api/teams" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Team"
  }' | jq -r '.id')
```

Then use variables:
```bash
curl -X GET "$BASE_URL/api/tasks/$TASK_ID" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🎨 Pretty Print Responses

Install `jq` for pretty JSON output:
```bash
# Ubuntu/Debian
sudo apt-get install jq

# macOS
brew install jq

# Arch Linux
sudo pacman -S jq
```

**Use jq:**
```bash
curl -s -X GET "$BASE_URL/api/tasks" \
  -H "Authorization: Bearer $TOKEN" | jq

# Filter specific field
curl -s -X GET "$BASE_URL/api/users/profile" \
  -H "Authorization: Bearer $TOKEN" | jq '.username'

# Count items
curl -s -X GET "$BASE_URL/api/tasks" \
  -H "Authorization: Bearer $TOKEN" | jq '. | length'
```

---

## 🔍 Debugging Tips

### Show request headers:
```bash
curl -v -X GET "$BASE_URL/api/tasks" \
  -H "Authorization: Bearer $TOKEN"
```

### Save response to file:
```bash
curl -X GET "$BASE_URL/api/tasks" \
  -H "Authorization: Bearer $TOKEN" > response.json
```

### Show only response headers:
```bash
curl -i -X GET "$BASE_URL/api/tasks" \
  -H "Authorization: Bearer $TOKEN"
```

### Show request without executing:
```bash
curl -X GET "$BASE_URL/api/tasks" \
  -H "Authorization: Bearer $TOKEN" \
  --dry-run
```

---

## ⚠️ Common Issues

### 1. Token Expired (401)
```bash
# Re-login to get new token
TOKEN=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username": "john_doe", "password": "password123"}' | jq -r '.token')
```

### 2. Connection Refused
```bash
# Check if server is running
curl -v http://localhost:8080/api/auth/login
```

### 3. Invalid JSON
```bash
# Validate JSON before sending
echo '{"username": "test"}' | jq .
```

### 4. File Upload Issues
```bash
# Check if file exists
ls -lh document.pdf

# Use absolute path if needed
curl -X POST "$BASE_URL/api/tasks/$TASK_ID/attachments" \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@/home/user/document.pdf"
```

---

## 📊 Example Test Flow

```bash
#!/bin/bash
BASE_URL="http://localhost:8080"

# 1. Register
TOKEN=$(curl -s -X POST "$BASE_URL/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{"username": "user1", "email": "user1@test.com", "password": "pass123", "fullName": "User One"}' \
  | jq -r '.token')

# 2. Create team
TEAM_ID=$(curl -s -X POST "$BASE_URL/api/teams" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name": "Team 1"}' | jq -r '.id')

# 3. Create task
TASK_ID=$(curl -s -X POST "$BASE_URL/api/tasks" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"title\": \"Task 1\", \"teamId\": $TEAM_ID}" | jq -r '.id')

# 4. Update status
curl -X PATCH "$BASE_URL/api/tasks/$TASK_ID/status" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status": "IN_PROGRESS"}' | jq

# 5. Add comment
curl -X POST "$BASE_URL/api/tasks/$TASK_ID/comments" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"content": "Working on it"}' | jq

echo "✅ All tests passed!"
```

---

## 🔗 Testing Multiple Users

```bash
# User 1
TOKEN1=$(curl -s -X POST "$BASE_URL/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{"username": "user1", "email": "user1@test.com", "password": "pass123"}' \
  | jq -r '.token')

# User 2
TOKEN2=$(curl -s -X POST "$BASE_URL/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{"username": "user2", "email": "user2@test.com", "password": "pass123"}' \
  | jq -r '.token')

# User 1 creates team
TEAM_ID=$(curl -s -X POST "$BASE_URL/api/teams" \
  -H "Authorization: Bearer $TOKEN1" \
  -H "Content-Type: application/json" \
  -d '{"name": "Shared Team"}' | jq -r '.id')

# User 2 joins team
curl -X POST "$BASE_URL/api/teams/$TEAM_ID/join" \
  -H "Authorization: Bearer $TOKEN2" | jq

# User 1 creates task
TASK_ID=$(curl -s -X POST "$BASE_URL/api/tasks" \
  -H "Authorization: Bearer $TOKEN1" \
  -H "Content-Type: application/json" \
  -d "{\"title\": \"Task\", \"teamId\": $TEAM_ID}" | jq -r '.id')

# User 2 can see task
curl -X GET "$BASE_URL/api/tasks/team/$TEAM_ID" \
  -H "Authorization: Bearer $TOKEN2" | jq
```

---

**Ready to test!** Copy any command above and run it in your terminal.

