package com.example.Collaborative_Task_Tracking_System.service;

import com.example.Collaborative_Task_Tracking_System.model.Attachment;
import com.example.Collaborative_Task_Tracking_System.model.Task;
import com.example.Collaborative_Task_Tracking_System.model.User;
import com.example.Collaborative_Task_Tracking_System.repository.AttachmentRepository;
import com.example.Collaborative_Task_Tracking_System.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AttachmentService {
    @Autowired
    private AttachmentRepository attachmentRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private AuthService authService;

    private static final String UPLOAD_DIR = "uploads/";

    public Attachment uploadAttachment(Long taskId, MultipartFile file) throws IOException {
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

        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename != null && originalFilename.contains(".") 
            ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
            : "";
        String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
        Path filePath = uploadPath.resolve(uniqueFilename);

        // Save file
        Files.copy(file.getInputStream(), filePath);

        // Create attachment record
        Attachment attachment = new Attachment();
        attachment.setFileName(originalFilename);
        attachment.setFilePath(filePath.toString());
        attachment.setFileType(file.getContentType());
        attachment.setFileSize(file.getSize());
        attachment.setTask(task);
        attachment.setUploadedBy(currentUser);

        return attachmentRepository.save(attachment);
    }

    public List<Attachment> getTaskAttachments(Long taskId) {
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

        return attachmentRepository.findByTask(task);
    }

    public void deleteAttachment(Long attachmentId) throws IOException {
        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new RuntimeException("Attachment not found"));

        User currentUser = authService.getCurrentUser();
        if (!attachment.getUploadedBy().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only delete your own attachments");
        }

        // Delete file from filesystem
        Path filePath = Paths.get(attachment.getFilePath());
        if (Files.exists(filePath)) {
            Files.delete(filePath);
        }

        attachmentRepository.delete(attachment);
    }
}

