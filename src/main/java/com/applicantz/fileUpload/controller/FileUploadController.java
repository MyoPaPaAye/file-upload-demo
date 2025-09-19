package com.applicantz.fileUpload.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.applicantz.fileUpload.service.FileUploadService;

@RestController
@RequestMapping("/api/files")
public class FileUploadController {
	
	@Autowired
    private FileUploadService fileUploadService;

    // Upload file
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) {

        try {
        	
        	// Validate file is provided
            if (file == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "No file provided"
                ));
            }

            // Validate filename
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Filename cannot be empty."
                ));
            }

            // Validate file extension
            if (!fileUploadService.isAllowedFile(originalFilename)) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Invalid file type. Only .txt and .csv are allowed."
                ));
            }

            Map<String, Object> response =
                    fileUploadService.uploadFile(file.getOriginalFilename(), file.getBytes());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "error", "Server error: unable to process file."
            ));
        }
    }

    // View all records
    @GetMapping("/records")
    public ResponseEntity<?> listRecords() {
        return ResponseEntity.ok(fileUploadService.listDatabaseRecords());
    }

}
