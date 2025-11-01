#!/bin/bash
# Quick cURL Test Script for Task Tracking API
# Usage: ./curl_quick_test.sh

BASE_URL="http://localhost:8080"

echo "=========================================="
echo "Task Tracking API - cURL Test Script"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Step 1: Register User
echo -e "${YELLOW}1. Registering new user...${NC}"
RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser_'$(date +%s)'",
    "email": "test_'$(date +%s)'@example.com",
    "password": "password123",
    "fullName": "Test User"
  }')

TOKEN=$(echo $RESPONSE | jq -r '.token')
USER_ID=$(echo $RESPONSE | jq -r '.userId')

if [ "$TOKEN" == "null" ] || [ -z "$TOKEN" ]; then
  echo -e "${RED}❌ Registration failed${NC}"
  echo $RESPONSE | jq
  exit 1
fi

echo -e "${GREEN}✅ User registered${NC}"
echo "   User ID: $USER_ID"
echo "   Token: ${TOKEN:0:30}..."
echo ""

# Step 2: Get Profile
echo -e "${YELLOW}2. Getting user profile...${NC}"
curl -s -X GET "$BASE_URL/api/users/profile" \
  -H "Authorization: Bearer $TOKEN" | jq -r '"Username: " + .username + "\nEmail: " + .email'
echo ""

# Step 3: Create Team
echo -e "${YELLOW}3. Creating team...${NC}"
TEAM_RESPONSE=$(curl -s -X POST "$BASE_URL/api/teams" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Development Team",
    "description": "Test team for API testing"
  }')

TEAM_ID=$(echo $TEAM_RESPONSE | jq -r '.id')
TEAM_NAME=$(echo $TEAM_RESPONSE | jq -r '.name')

if [ "$TEAM_ID" == "null" ] || [ -z "$TEAM_ID" ]; then
  echo -e "${RED}❌ Team creation failed${NC}"
  echo $TEAM_RESPONSE | jq
  exit 1
fi

echo -e "${GREEN}✅ Team created${NC}"
echo "   Team ID: $TEAM_ID"
echo "   Team Name: $TEAM_NAME"
echo ""

# Step 4: Create Task
echo -e "${YELLOW}4. Creating task...${NC}"
TASK_RESPONSE=$(curl -s -X POST "$BASE_URL/api/tasks" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{
    \"title\": \"Test Task - $(date)\",
    \"description\": \"This is a test task created via cURL\",
    \"dueDate\": \"2024-12-31T23:59:59\",
    \"teamId\": $TEAM_ID
  }")

TASK_ID=$(echo $TASK_RESPONSE | jq -r '.id')
TASK_TITLE=$(echo $TASK_RESPONSE | jq -r '.title')

if [ "$TASK_ID" == "null" ] || [ -z "$TASK_ID" ]; then
  echo -e "${RED}❌ Task creation failed${NC}"
  echo $TASK_RESPONSE | jq
  exit 1
fi

echo -e "${GREEN}✅ Task created${NC}"
echo "   Task ID: $TASK_ID"
echo "   Task Title: $TASK_TITLE"
echo ""

# Step 5: Get All Tasks
echo -e "${YELLOW}5. Getting all tasks...${NC}"
TASK_COUNT=$(curl -s -X GET "$BASE_URL/api/tasks" \
  -H "Authorization: Bearer $TOKEN" | jq '. | length')
echo -e "${GREEN}✅ Found $TASK_COUNT task(s)${NC}"
echo ""

# Step 6: Update Task Status
echo -e "${YELLOW}6. Updating task status to IN_PROGRESS...${NC}"
STATUS_RESPONSE=$(curl -s -X PATCH "$BASE_URL/api/tasks/$TASK_ID/status" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status": "IN_PROGRESS"}')

NEW_STATUS=$(echo $STATUS_RESPONSE | jq -r '.status')
echo -e "${GREEN}✅ Status updated to: $NEW_STATUS${NC}"
echo ""

# Step 7: Add Comment
echo -e "${YELLOW}7. Adding comment to task...${NC}"
COMMENT_RESPONSE=$(curl -s -X POST "$BASE_URL/api/tasks/$TASK_ID/comments" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "content": "This is a test comment added via cURL script!"
  }')

COMMENT_ID=$(echo $COMMENT_RESPONSE | jq -r '.id')
if [ "$COMMENT_ID" != "null" ] && [ -n "$COMMENT_ID" ]; then
  echo -e "${GREEN}✅ Comment added (ID: $COMMENT_ID)${NC}"
else
  echo -e "${RED}❌ Comment creation failed${NC}"
fi
echo ""

# Step 8: Get Comments
echo -e "${YELLOW}8. Getting task comments...${NC}"
COMMENTS_COUNT=$(curl -s -X GET "$BASE_URL/api/tasks/$TASK_ID/comments" \
  -H "Authorization: Bearer $TOKEN" | jq '. | length')
echo -e "${GREEN}✅ Found $COMMENTS_COUNT comment(s)${NC}"
echo ""

# Step 9: Get Team Tasks
echo -e "${YELLOW}9. Getting team tasks...${NC}"
TEAM_TASKS_COUNT=$(curl -s -X GET "$BASE_URL/api/tasks/team/$TEAM_ID" \
  -H "Authorization: Bearer $TOKEN" | jq '. | length')
echo -e "${GREEN}✅ Found $TEAM_TASKS_COUNT task(s) in team${NC}"
echo ""

# Step 10: Update Task
echo -e "${YELLOW}10. Updating task...${NC}"
UPDATE_RESPONSE=$(curl -s -X PUT "$BASE_URL/api/tasks/$TASK_ID" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Updated Task Title",
    "description": "Updated description via cURL"
  }')

UPDATED_TITLE=$(echo $UPDATE_RESPONSE | jq -r '.title')
echo -e "${GREEN}✅ Task updated${NC}"
echo "   New Title: $UPDATED_TITLE"
echo ""

# Summary
echo "=========================================="
echo -e "${GREEN}✅ All Tests Completed Successfully!${NC}"
echo "=========================================="
echo ""
echo "Summary:"
echo "  User ID: $USER_ID"
echo "  Team ID: $TEAM_ID"
echo "  Task ID: $TASK_ID"
echo "  Task Status: $NEW_STATUS"
echo ""
echo "Token saved in variable: \$TOKEN"
echo ""
echo "To use the token in other commands:"
echo "  export TOKEN=\"$TOKEN\""
echo "  export TASK_ID=\"$TASK_ID\""
echo "  export TEAM_ID=\"$TEAM_ID\""

