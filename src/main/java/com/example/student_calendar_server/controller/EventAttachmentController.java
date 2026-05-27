package com.example.student_calendar_server.controller;

import com.example.student_calendar_server.entity.EventAttachment;
import com.example.student_calendar_server.repository.EventAttachmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/attachments")
public class EventAttachmentController {

    @Autowired
    private EventAttachmentRepository attachmentRepository;

    @Value("${file.upload.dir}")
    private String uploadDir;

    @PostMapping("/upload/{eventId}")
    public ResponseEntity<?> uploadAttachment(@PathVariable Long eventId, @RequestParam("file") MultipartFile file) {
        try {
            String originalName = file.getOriginalFilename();
            String storedName = UUID.randomUUID().toString() + "_" + originalName;
            Path filePath = Paths.get(uploadDir + storedName);
            Files.createDirectories(filePath.getParent());
            file.transferTo(filePath.toFile());

            EventAttachment att = new EventAttachment();
            att.setEventId(eventId);
            att.setFileName(originalName);
            att.setFilePath(filePath.toString());
            att.setMimeType(file.getContentType());
            att.setFileSize(file.getSize());
            attachmentRepository.save(att);
            return ResponseEntity.ok().build();
        } catch (IOException e) {
            return ResponseEntity.status(500).body("File upload failed");
        }
    }

    @GetMapping("/event/{eventId}")
    public List<EventAttachment> getAttachments(@PathVariable Long eventId) {
        return attachmentRepository.findByEventId(eventId);
    }

    @DeleteMapping("/{attachmentId}")
    public ResponseEntity<?> deleteAttachment(@PathVariable Long attachmentId) {
        EventAttachment att = attachmentRepository.findById(attachmentId).orElse(null);
        if (att == null) return ResponseEntity.notFound().build();
        File file = new File(att.getFilePath());
        if (file.exists()) file.delete();
        attachmentRepository.deleteById(attachmentId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/download/{attachmentId}")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long attachmentId) throws Exception {
        EventAttachment att = attachmentRepository.findById(attachmentId).orElse(null);
        if (att == null) return ResponseEntity.notFound().build();
        Path filePath = Paths.get(att.getFilePath());
        Resource resource = new UrlResource(filePath.toUri());
        if (!resource.exists()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + att.getFileName() + "\"")
                .body(resource);
    }
}