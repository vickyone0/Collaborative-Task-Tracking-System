package com.example.Collaborative_Task_Tracking_System.controller;

import com.example.Collaborative_Task_Tracking_System.model.Attachment;
import com.example.Collaborative_Task_Tracking_System.service.AttachmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks/{taskId}/attachments")
@CrossOrigin(origins = "*")
public class AttachmentController {
    @Autowired
    private AttachmentService attachmentService;

    @PostMapping
    public ResponseEntity<?> uploadAttachment(
            @PathVariable Long taskId,
            @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "File is empty"));
            }
            Attachment attachment = attachmentService.uploadAttachment(taskId, file);
            return ResponseEntity.status(HttpStatus.CREATED).body(attachmentToMap(attachment));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to upload file: " + e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAttachments(@PathVariable Long taskId) {
        try {
            List<Attachment> attachments = attachmentService.getTaskAttachments(taskId);
            return ResponseEntity.ok(attachments.stream().map(this::attachmentToMap).toList());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{attachmentId}")
    public ResponseEntity<?> deleteAttachment(@PathVariable Long taskId, @PathVariable Long attachmentId) {
        try {
            attachmentService.deleteAttachment(attachmentId);
            return ResponseEntity.ok(Map.of("message", "Attachment deleted successfully"));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete file: " + e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    private Map<String, Object> attachmentToMap(Attachment attachment) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", attachment.getId());
        map.put("fileName", attachment.getFileName());
        map.put("filePath", attachment.getFilePath());
        map.put("fileType", attachment.getFileType());
        map.put("fileSize", attachment.getFileSize());
        map.put("createdAt", attachment.getCreatedAt());
        
        if (attachment.getUploadedBy() != null) {
            Map<String, Object> user = new HashMap<>();
            user.put("id", attachment.getUploadedBy().getId());
            user.put("username", attachment.getUploadedBy().getUsername());
            map.put("uploadedBy", user);
        }
        
        return map;
    }
}

