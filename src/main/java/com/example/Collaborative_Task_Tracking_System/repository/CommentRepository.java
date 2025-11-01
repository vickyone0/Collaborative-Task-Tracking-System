package com.example.Collaborative_Task_Tracking_System.repository;

import com.example.Collaborative_Task_Tracking_System.model.Comment;
import com.example.Collaborative_Task_Tracking_System.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByTaskOrderByCreatedAtAsc(Task task);
}

