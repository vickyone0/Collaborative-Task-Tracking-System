package com.example.Collaborative_Task_Tracking_System.controller;

import com.example.Collaborative_Task_Tracking_System.dto.TaskRequest;
import com.example.Collaborative_Task_Tracking_System.model.Task;
import com.example.Collaborative_Task_Tracking_System.model.TaskStatus;
import com.example.Collaborative_Task_Tracking_System.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {
    @Autowired
    private TaskService taskService;

    @PostMapping
    public ResponseEntity<?> createTask(@Valid @RequestBody TaskRequest request) {
        try {
            Task task = taskService.createTask(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(taskToMap(task));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder) {
        try {
            List<Task> tasks;
            
            if (search != null && !search.isEmpty()) {
                tasks = taskService.searchTasks(search);
            } else if (status != null) {
                tasks = taskService.getMyTasks(status);
            } else {
                tasks = taskService.getAllTasksForUser();
            }

            // Simple sorting (can be enhanced)
            if (sortBy != null) {
                tasks.sort((t1, t2) -> {
                    int result = 0;
                    switch (sortBy.toLowerCase()) {
                        case "title":
                            result = t1.getTitle().compareToIgnoreCase(t2.getTitle());
                            break;
                        case "duedate":
                            if (t1.getDueDate() == null && t2.getDueDate() == null) result = 0;
                            else if (t1.getDueDate() == null) result = 1;
                            else if (t2.getDueDate() == null) result = -1;
                            else result = t1.getDueDate().compareTo(t2.getDueDate());
                            break;
                        case "status":
                            result = t1.getStatus().compareTo(t2.getStatus());
                            break;
                        default:
                            result = t1.getCreatedAt().compareTo(t2.getCreatedAt());
                    }
                    return "desc".equalsIgnoreCase(sortOrder) ? -result : result;
                });
            }

            return ResponseEntity.ok(tasks.stream().map(this::taskToMap).toList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTask(@PathVariable Long id) {
        try {
            Task task = taskService.getTaskById(id);
            return ResponseEntity.ok(taskToMap(task));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        try {
            Task task = taskService.updateTask(id, request);
            return ResponseEntity.ok(taskToMap(task));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateTaskStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            TaskStatus status = TaskStatus.valueOf(body.get("status").toUpperCase());
            Task task = taskService.updateTaskStatus(id, status);
            return ResponseEntity.ok(taskToMap(task));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Invalid status"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id) {
        try {
            taskService.deleteTask(id);
            return ResponseEntity.ok(Map.of("message", "Task deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/team/{teamId}")
    public ResponseEntity<?> getTeamTasks(@PathVariable Long teamId) {
        try {
            List<Task> tasks = taskService.getTeamTasks(teamId);
            return ResponseEntity.ok(tasks.stream().map(this::taskToMap).toList());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    private Map<String, Object> taskToMap(Task task) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", task.getId());
        map.put("title", task.getTitle());
        map.put("description", task.getDescription());
        map.put("status", task.getStatus());
        map.put("dueDate", task.getDueDate());
        map.put("createdAt", task.getCreatedAt());
        map.put("updatedAt", task.getUpdatedAt());
        
        if (task.getCreator() != null) {
            Map<String, Object> creator = new HashMap<>();
            creator.put("id", task.getCreator().getId());
            creator.put("username", task.getCreator().getUsername());
            map.put("creator", creator);
        }
        
        if (task.getAssignee() != null) {
            Map<String, Object> assignee = new HashMap<>();
            assignee.put("id", task.getAssignee().getId());
            assignee.put("username", task.getAssignee().getUsername());
            map.put("assignee", assignee);
        }
        
        if (task.getTeam() != null) {
            Map<String, Object> team = new HashMap<>();
            team.put("id", task.getTeam().getId());
            team.put("name", task.getTeam().getName());
            map.put("team", team);
        }
        
        return map;
    }
}

