package com.example.Collaborative_Task_Tracking_System.repository;

import com.example.Collaborative_Task_Tracking_System.model.Attachment;
import com.example.Collaborative_Task_Tracking_System.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findByTask(Task task);
}

