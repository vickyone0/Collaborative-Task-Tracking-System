package com.example.Collaborative_Task_Tracking_System.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class NotificationService {
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public void sendTaskAssignmentNotification(Long userId, String taskTitle, Long taskId) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "TASK_ASSIGNED");
        notification.put("message", "You have been assigned to task: " + taskTitle);
        notification.put("taskId", taskId);
        notification.put("timestamp", System.currentTimeMillis());

        messagingTemplate.convertAndSend("/topic/user/" + userId, notification);
    }

    public void sendTaskUpdateNotification(Long userId, String taskTitle, Long taskId, String updateType) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "TASK_UPDATED");
        notification.put("message", "Task '" + taskTitle + "' has been updated: " + updateType);
        notification.put("taskId", taskId);
        notification.put("updateType", updateType);
        notification.put("timestamp", System.currentTimeMillis());

        messagingTemplate.convertAndSend("/topic/user/" + userId, notification);
    }

    public void sendCommentNotification(Long userId, String taskTitle, Long taskId, String commenter) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "COMMENT_ADDED");
        notification.put("message", commenter + " commented on task: " + taskTitle);
        notification.put("taskId", taskId);
        notification.put("timestamp", System.currentTimeMillis());

        messagingTemplate.convertAndSend("/topic/user/" + userId, notification);
    }
}

