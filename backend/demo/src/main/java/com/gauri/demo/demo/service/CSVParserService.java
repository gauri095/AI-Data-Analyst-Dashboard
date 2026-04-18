package com.gauri.demo.demo.service;

import com.gauri.demo.demo.exception.CSVParsingException;
import com.gauri.demo.demo.model.dto.ColumnInfo;
import com.gauri.demo.demo.model.dto.UploadResponse;
import com.gauri.demo.demo.model.entity.DataFile;
import com.gauri.demo.demo.repository.DataFileRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CSVParserService {

    private final DataFileRepository repository;
    private final ObjectMapper objectMapper;

    // FIX: read upload directory from config (application.yml)
    @Value("${file.upload.dir:${java.io.tmpdir}/ai-analyst-uploads}")
    private String uploadDir;

    public UploadResponse parseAndSaveCSV(MultipartFile file, String userId) {
        try {
            // FIX: ensure upload directory exists
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath);

            // Parse CSV headers and records first (from stream, before saving)
            List<CSVRecord> records;
            List<String> headerNames;

            try (CSVParser parser = new CSVParser(
                    new InputStreamReader(file.getInputStream()),
                    CSVFormat.DEFAULT.builder()
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .setIgnoreEmptyLines(true)
                            .setTrim(true)
                            .build())) {

                records     = parser.getRecords();
                headerNames = parser.getHeaderNames();
            }

            if (records.isEmpty()) {
                throw new CSVParsingException("CSV file has no data rows");
            }
            if (headerNames.isEmpty()) {
                throw new CSVParsingException("CSV file has no header row");
            }

            // Build column metadata with basic type inference
            List<ColumnInfo> columns = new ArrayList<>();
            for (String header : headerNames) {
                String sampleValue = records.isEmpty() ? null : records.get(0).get(header);
                String type = inferType(records, header);
                columns.add(new ColumnInfo(header, type, sampleValue, 0, null, null, null));
            }

            // FIX: save the file to disk so DataAnalysisService can re-read it later
            String storedFilename = UUID.randomUUID() + ".csv";
            Path filePath = uploadPath.resolve(storedFilename);
            file.transferTo(filePath.toFile());
            log.info("Saved CSV to: {}", filePath);

            // Persist metadata
            DataFile dataFile = new DataFile();
            dataFile.setFilename(storedFilename);
            dataFile.setOriginalFilename(file.getOriginalFilename());
            dataFile.setFilePath(filePath.toString()); // FIX: was never set before
            dataFile.setRowCount(records.size());
            dataFile.setColumnCount(headerNames.size());
            dataFile.setColumnsInfo(objectMapper.writeValueAsString(columns));
            dataFile.setCreatedBy(userId);
            dataFile.setFileSize(file.getSize());

            dataFile = repository.save(dataFile);

            return new UploadResponse(
                    dataFile.getId(),
                    dataFile.getOriginalFilename(),
                    records.size(),
                    headerNames.size(),
                    columns,
                    dataFile.getUploadedAt(),
                    "Upload successful"
            );

        } catch (CSVParsingException e) {
            throw e; // re-throw without wrapping
        } catch (IOException e) {
            throw new CSVParsingException("Failed to read uploaded file: " + e.getMessage());
        } catch (Exception e) {
            throw new CSVParsingException("Failed to parse CSV: " + e.getMessage());
        }
    }

    /**
     * Basic column type inference from a sample of rows.
     */
    private String inferType(List<CSVRecord> records, String column) {
        int sample = Math.min(records.size(), 20);
        int numericCount = 0;

        for (int i = 0; i < sample; i++) {
            String val = records.get(i).get(column);
            if (val == null || val.isBlank()) continue;
            try {
                Double.parseDouble(val.replace(",", ""));
                numericCount++;
            } catch (NumberFormatException ignored) { /* string */ }
        }

        // If â‰¥ 70% of sampled values are numeric, treat column as NUMBER
        return (numericCount >= sample * 0.7 && sample > 0) ? "NUMBER" : "STRING";
    }
}
