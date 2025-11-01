package com.example.Collaborative_Task_Tracking_System.repository;

import com.example.Collaborative_Task_Tracking_System.model.Task;
import com.example.Collaborative_Task_Tracking_System.model.TaskStatus;
import com.example.Collaborative_Task_Tracking_System.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByAssignee(User assignee);
    List<Task> findByCreator(User creator);
    List<Task> findByStatus(TaskStatus status);
    List<Task> findByAssigneeAndStatus(User assignee, TaskStatus status);
    Optional<Task> findByIdAndAssignee(Long id, User assignee);
    
    @Query("SELECT t FROM Task t WHERE t.assignee = :user OR t.creator = :user")
    List<Task> findTasksForUser(@Param("user") User user);
    
    @Query("SELECT t FROM Task t WHERE " +
           "(LOWER(t.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Task> searchTasks(@Param("query") String query);
    
    @Query("SELECT t FROM Task t WHERE t.team.id = :teamId")
    List<Task> findByTeamId(@Param("teamId") Long teamId);
}

