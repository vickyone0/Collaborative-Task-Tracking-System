package com.example.Collaborative_Task_Tracking_System.service;

import com.example.Collaborative_Task_Tracking_System.model.Comment;
import com.example.Collaborative_Task_Tracking_System.model.Task;
import com.example.Collaborative_Task_Tracking_System.model.User;
import com.example.Collaborative_Task_Tracking_System.repository.CommentRepository;
import com.example.Collaborative_Task_Tracking_System.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CommentService {
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private AuthService authService;

    @Autowired(required = false)
    private NotificationService notificationService;

    public Comment addComment(Long taskId, String content) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to the task
        if (task.getTeam() != null && !task.getTeam().getMembers().contains(currentUser)) {
            throw new RuntimeException("You don't have access to this task");
        }
        if (task.getTeam() == null && 
            !task.getCreator().getId().equals(currentUser.getId()) &&
            (task.getAssignee() == null || !task.getAssignee().getId().equals(currentUser.getId()))) {
            throw new RuntimeException("You don't have access to this task");
        }

        Comment comment = new Comment(content, task, currentUser);
        Comment savedComment = commentRepository.save(comment);
        
        if (notificationService != null) {
            // Notify task creator and assignee
            if (task.getCreator() != null && !task.getCreator().getId().equals(currentUser.getId())) {
                notificationService.sendCommentNotification(
                    task.getCreator().getId(), task.getTitle(), task.getId(), currentUser.getUsername());
            }
            if (task.getAssignee() != null && !task.getAssignee().getId().equals(currentUser.getId())) {
                notificationService.sendCommentNotification(
                    task.getAssignee().getId(), task.getTitle(), task.getId(), currentUser.getUsername());
            }
        }
        
        return savedComment;
    }

    public List<Comment> getTaskComments(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to the task
        if (task.getTeam() != null && !task.getTeam().getMembers().contains(currentUser)) {
            throw new RuntimeException("You don't have access to this task");
        }
        if (task.getTeam() == null && 
            !task.getCreator().getId().equals(currentUser.getId()) &&
            (task.getAssignee() == null || !task.getAssignee().getId().equals(currentUser.getId()))) {
            throw new RuntimeException("You don't have access to this task");
        }

        return commentRepository.findByTaskOrderByCreatedAtAsc(task);
    }

    public void deleteComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        User currentUser = authService.getCurrentUser();
        if (!comment.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only delete your own comments");
        }

        commentRepository.delete(comment);
    }
}

