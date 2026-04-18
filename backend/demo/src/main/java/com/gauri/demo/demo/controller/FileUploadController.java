package com.gauri.demo.demo.controller;

import com.gauri.demo.demo.exception.*;
import com.gauri.demo.demo.model.dto.ColumnInfo;
import com.gauri.demo.demo.model.dto.UploadResponse;
import com.gauri.demo.demo.model.entity.DataFile;
import com.gauri.demo.demo.repository.DataFileRepository;
import com.gauri.demo.demo.service.CSVParserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
// âœ… FIX 1: was "/files" â€” application.properties sets context-path=/api
// so this controller was reachable at /files/upload, not /api/files/upload
@RequestMapping("/files")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class FileUploadController {

    private static final Logger log = LoggerFactory.getLogger(FileUploadController.class);

    @Autowired private CSVParserService    csvParserService;
    @Autowired private DataFileRepository  fileRepository;
    @Autowired private ObjectMapper        objectMapper;

    // â”€â”€â”€ Upload â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "userId", defaultValue = "default-user") String userId) {

        try {
            // âœ… FIX 2: removed unreachable "file == null" check â€” Spring
            // throws before reaching this method if MultipartFile is absent.
            // The log line above it already calls file.getOriginalFilename()
            // so null could never reach the if-block anyway.
            if (file.isEmpty()) {
                throw new ValidationException("file", "File cannot be empty (0 bytes)");
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isBlank()) {
                throw new ValidationException("file", "Filename is missing");
            }

            if (!originalFilename.toLowerCase().endsWith(".csv")) {
                throw new ValidationException("file", "File must have .csv extension");
            }

            // âœ… FIX 3: was 10 * 1024 * 1024 (int) â€” use long literal to
            // avoid silent overflow for files approaching Integer.MAX_VALUE
            long maxSize = 10L * 1024 * 1024;
            if (file.getSize() > maxSize) {
                throw new ValidationException("file",
                        String.format("File size exceeds 10MB (%.2f MB provided)",
                                file.getSize() / (1024.0 * 1024.0)));
            }

            if (userId == null || userId.isBlank()) {
                throw new ValidationException("userId", "User ID is required");
            }

            log.info("Uploading file: {}, size: {} bytes, user: {}",
                    originalFilename, file.getSize(), userId);

            UploadResponse response = csvParserService.parseAndSaveCSV(file, userId);

            log.info("Upload successful â€” fileId: {}, rows: {}, cols: {}",
                    response.getFileId(), response.getRowCount(), response.getColumnCount());

            return ResponseEntity.ok(response);

        } catch (ValidationException e) {
            log.warn("Validation error: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), "VALIDATION_ERROR", HttpStatus.BAD_REQUEST);
        } catch (CSVParsingException e) {
            log.warn("CSV parsing error: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), "CSV_PARSING_ERROR", HttpStatus.BAD_REQUEST);
        } catch (FileOperationException e) {
            log.error("File operation error: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), "FILE_OPERATION_ERROR", HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            log.error("Unexpected upload error: {}", e.getMessage(), e);
            return buildErrorResponse("Upload failed", "INTERNAL_ERROR", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // â”€â”€â”€ Get file info â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @GetMapping("/{fileId}")
    public ResponseEntity<?> getFileInfo(
            @PathVariable String fileId,
            @RequestParam(defaultValue = "default-user") String userId) {

        try {
            UUID uuid;
            try {
                uuid = UUID.fromString(fileId);
            } catch (IllegalArgumentException e) {
                return buildErrorResponse("Invalid file ID format (must be UUID)",
                        "INVALID_ID", HttpStatus.BAD_REQUEST);
            }

            DataFile dataFile = fileRepository.findByIdAndCreatedBy(uuid, userId)
                    .orElseThrow(() -> new ResourceNotFoundException("File", fileId));

            // âœ… FIX 4: column JSON parsing isolated in its own try-catch â€”
            // corrupt columnsInfo no longer crashes the entire endpoint
            List<ColumnInfo> columns;
            try {
                columns = objectMapper.readValue(
                        dataFile.getColumnsInfo(),
                        objectMapper.getTypeFactory()
                                .constructCollectionType(List.class, ColumnInfo.class));
            } catch (Exception e) {
                log.error("Failed to parse column info for file {}: {}", fileId, e.getMessage());
                columns = Collections.emptyList(); // degrade gracefully
            }

            // âœ… FIX 5: LinkedHashMap keeps JSON field order consistent
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("fileId",           dataFile.getId());
            response.put("filename",          dataFile.getFilename());
            response.put("originalFilename",  dataFile.getOriginalFilename());
            response.put("rowCount",          dataFile.getRowCount());
            response.put("columnCount",       dataFile.getColumnCount());
            response.put("columns",           columns);
            response.put("uploadedAt",        dataFile.getUploadedAt());
            response.put("fileSize",          dataFile.getFileSize());

            return ResponseEntity.ok(response);

        } catch (ResourceNotFoundException e) {
            log.warn("File not found: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), e.getErrorCode(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            log.error("Error fetching file info: {}", e.getMessage(), e);
            return buildErrorResponse("Failed to fetch file", "INTERNAL_ERROR",
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // â”€â”€â”€ List files â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @GetMapping
    public ResponseEntity<?> listFiles(
            @RequestParam(defaultValue = "default-user") String userId) {

        try {
            log.info("Listing files for user: {}", userId);

            List<DataFile> files = fileRepository.findByCreatedByOrderByUploadedAtDesc(userId);

            List<Map<String, Object>> fileList = new ArrayList<>();
            for (DataFile file : files) {
                // âœ… FIX 6: LinkedHashMap for consistent field order
                Map<String, Object> fileInfo = new LinkedHashMap<>();
                fileInfo.put("fileId",      file.getId());
                fileInfo.put("filename",    file.getFilename());
                fileInfo.put("rowCount",    file.getRowCount());
                fileInfo.put("columnCount", file.getColumnCount());
                fileInfo.put("uploadedAt",  file.getUploadedAt());
                fileInfo.put("fileSize",    file.getFileSize());
                fileList.add(fileInfo);
            }

            return ResponseEntity.ok(Map.of(
                    "totalFiles", files.size(),
                    "files",      fileList
            ));

        } catch (Exception e) {
            log.error("Error listing files: {}", e.getMessage(), e);
            return buildErrorResponse("Failed to list files", "DATABASE_ERROR",
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // â??â??â?? Delete file â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??
    @DeleteMapping("/{fileId}")
    public ResponseEntity<?> deleteFile(
            @PathVariable String fileId,
            @RequestParam(defaultValue = "default-user") String userId) {

        try {
            // â?? FIX 7: UUID parse guarded â?? was falling through to generic 500
            UUID uuid;
            try {
                uuid = UUID.fromString(fileId);
            } catch (IllegalArgumentException e) {
                return buildErrorResponse("Invalid file ID format (must be UUID)",
                        "INVALID_ID", HttpStatus.BAD_REQUEST);
            }

            DataFile dataFile = fileRepository.findByIdAndCreatedBy(uuid, userId)
                    .orElseThrow(() -> new ResourceNotFoundException("File", fileId));

            fileRepository.delete(dataFile);
            log.info("File deleted: {}", fileId);

            return ResponseEntity.ok(Map.of(
                    "message", "File deleted successfully",
                    "fileId",  fileId
            ));

        } catch (ResourceNotFoundException e) {
            log.warn("File not found for deletion: {}", e.getMessage());
            // â?? FIX 8: was returning 400 for a missing resource â?? correct is 404
            return buildErrorResponse(e.getMessage(), e.getErrorCode(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            log.error("Error deleting file: {}", e.getMessage(), e);
            return buildErrorResponse("Failed to delete file", "INTERNAL_ERROR",
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // â??â??â?? Health â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "status",    "UP",
                "service",   "File Upload API",
                "timestamp", System.currentTimeMillis()
        ));
    }

    // â??â??â?? Helper â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??
    // â?? FIX 9: takes HttpStatus enum instead of raw int â??
    // eliminates magic numbers and prevents wrong-status bugs
    private ResponseEntity<?> buildErrorResponse(
            String message, String code, HttpStatus status) {

        Map<String, Object> error = new LinkedHashMap<>();
        error.put("error",     true);
        error.put("code",      code);
        error.put("message",   message);
        error.put("status",    status.value());
        error.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.status(status).body(error);
    }
}