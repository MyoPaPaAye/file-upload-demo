package com.applicantz.fileUpload.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;
import org.springframework.stereotype.Service;

@Service
public class FileUploadService {
	
	private static final Logger logger = Logger.getLogger(FileUploadService.class.getName());

    // In-memory database simulation
    private final List<Map<String, Object>> inMemoryDB = new ArrayList<>();

    // Validate file extensions
    public boolean isAllowedFile(String filename) {
    	String lower = filename.toLowerCase();
        return lower.endsWith(".txt") || lower.endsWith(".csv");
    }
    
    // Process file content to count lines and words
    public Map<String, Object> processFile(String filename, byte[] content) {
        logger.info("Processing file: " + filename);
        
        if (content == null) {
            throw new IllegalArgumentException("No file content provided.");
        }
        
        String text = new String(content, StandardCharsets.UTF_8);

        // Normalize line endings
        String normalized = text.replace("\r\n", "\n").replace("\r", "\n");

        // Count lines
        List<String> lines = Arrays.asList(normalized.split("\n", -1));
        long lineCount = lines.size();
        if (lineCount == 1 && lines.get(0).isEmpty()) {
            lineCount = 0;
        } else if (!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) {
            lineCount--;
        }

        // Count words
        long wordCount = 0;
        if (normalized.trim().length() > 0) {
            // split by whitespace
            String[] words = normalized.trim().split("\\s+");
            for (String word : words) {
                if (word != null && word.length() > 0) {
                    wordCount++;
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("filename", filename);
        result.put("lines", lineCount);
        result.put("words", wordCount);

        logger.info("Finished processing file: " + filename +
                " (lines=" + lineCount + ", words=" + wordCount + ")");
        return result;
    }
    
    // Save processed data to in-memory DB
    public Map<String, Object> saveToDatabase(Map<String, Object> record) {
        Map<String, Object> stored = new HashMap<>(record);
        stored.put("id", UUID.randomUUID().toString());
        stored.put("uploaded_at", Instant.now().toString());
        inMemoryDB.add(stored);
        logger.info("Saved processed record with id=" + stored.get("id"));
        return stored;
    }

    // Upload method
    public Map<String, Object> uploadFile(String filename, byte[] content) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> processed = processFile(filename, content);
            Map<String, Object> saved = saveToDatabase(processed);
            response.put("success", true);
            response.put("record", saved);
            return response;
        } catch (Exception ex) {
            logger.severe("Error while processing file " + filename + ": " + ex.getMessage());
            response.put("success", false);
            response.put("error", "An unexpected error occurred while processing the file.");
            return response;
        }
    }

    public List<Map<String, Object>> listDatabaseRecords() {
        return new ArrayList<>(inMemoryDB);
    }
}
