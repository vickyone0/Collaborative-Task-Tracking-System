package com.example.Collaborative_Task_Tracking_System.service;

import com.example.Collaborative_Task_Tracking_System.dto.TaskRequest;
import com.example.Collaborative_Task_Tracking_System.model.Task;
import com.example.Collaborative_Task_Tracking_System.model.TaskStatus;
import com.example.Collaborative_Task_Tracking_System.model.Team;
import com.example.Collaborative_Task_Tracking_System.model.User;
import com.example.Collaborative_Task_Tracking_System.repository.TaskRepository;
import com.example.Collaborative_Task_Tracking_System.repository.TeamRepository;
import com.example.Collaborative_Task_Tracking_System.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskService {
    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private AuthService authService;

    @Autowired(required = false)
    private NotificationService notificationService;

    @Autowired(required = false)
    private AIService aiService;

    public Task createTask(TaskRequest request) {
        User creator = authService.getCurrentUser();
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        task.setCreator(creator);
        task.setStatus(TaskStatus.OPEN);

        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new RuntimeException("Assignee not found"));
            task.setAssignee(assignee);
        }

        if (request.getTeamId() != null) {
            Team team = teamRepository.findById(request.getTeamId())
                    .orElseThrow(() -> new RuntimeException("Team not found"));
            if (!team.getMembers().contains(creator)) {
                throw new RuntimeException("You are not a member of this team");
            }
            task.setTeam(team);
        }

        return taskRepository.save(task);
    }

    public Task updateTask(Long taskId, TaskRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        User currentUser = authService.getCurrentUser();
        if (!task.getCreator().getId().equals(currentUser.getId()) &&
            (task.getAssignee() == null || !task.getAssignee().getId().equals(currentUser.getId()))) {
            throw new RuntimeException("You don't have permission to update this task");
        }

        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }
        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new RuntimeException("Assignee not found"));
            User oldAssignee = task.getAssignee();
            task.setAssignee(assignee);
            if (notificationService != null && (oldAssignee == null || !oldAssignee.getId().equals(assignee.getId()))) {
                notificationService.sendTaskAssignmentNotification(
                    assignee.getId(), task.getTitle(), task.getId());
            }
        }

        Task updatedTask = taskRepository.save(task);
        if (notificationService != null && task.getAssignee() != null && 
            !task.getAssignee().getId().equals(currentUser.getId())) {
            notificationService.sendTaskUpdateNotification(
                task.getAssignee().getId(), task.getTitle(), task.getId(), "Task updated");
        }
        return updatedTask;
    }

    public Task getTaskById(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        
        User currentUser = authService.getCurrentUser();
        if (task.getTeam() != null && !task.getTeam().getMembers().contains(currentUser)) {
            throw new RuntimeException("You don't have access to this task");
        }
        if (task.getTeam() == null && 
            !task.getCreator().getId().equals(currentUser.getId()) &&
            (task.getAssignee() == null || !task.getAssignee().getId().equals(currentUser.getId()))) {
            throw new RuntimeException("You don't have access to this task");
        }
        
        return task;
    }

    public List<Task> getMyTasks(TaskStatus status) {
        User currentUser = authService.getCurrentUser();
        if (status != null) {
            return taskRepository.findByAssigneeAndStatus(currentUser, status);
        }
        return taskRepository.findByAssignee(currentUser);
    }

    public List<Task> getAllTasksForUser() {
        User currentUser = authService.getCurrentUser();
        return taskRepository.findTasksForUser(currentUser);
    }

    public Task updateTaskStatus(Long taskId, TaskStatus status) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        User currentUser = authService.getCurrentUser();
        if (!task.getAssignee().getId().equals(currentUser.getId()) &&
            !task.getCreator().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You don't have permission to update this task status");
        }

        task.setStatus(status);
        Task updatedTask = taskRepository.save(task);
        
        if (notificationService != null && task.getAssignee() != null) {
            notificationService.sendTaskUpdateNotification(
                task.getAssignee().getId(), task.getTitle(), task.getId(), "Status changed to " + status);
        }
        
        return updatedTask;
    }

    public List<Task> searchTasks(String query) {
        return taskRepository.searchTasks(query);
    }

    public void deleteTask(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        User currentUser = authService.getCurrentUser();
        if (!task.getCreator().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Only task creator can delete the task");
        }

        taskRepository.delete(task);
    }

    public List<Task> getTeamTasks(Long teamId) {
        User currentUser = authService.getCurrentUser();
        teamRepository.findByIdAndMembersContaining(teamId, currentUser)
                .orElseThrow(() -> new RuntimeException("Team not found or you are not a member"));
        
        return taskRepository.findByTeamId(teamId);
    }
}

