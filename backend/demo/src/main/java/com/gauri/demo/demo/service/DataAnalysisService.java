package com.gauri.demo.demo.service;

import com.gauri.demo.demo.model.dto.*;
import com.gauri.demo.demo.model.entity.Analysis;
import com.gauri.demo.demo.model.entity.DataFile;
import com.gauri.demo.demo.repository.AnalysisRepository;
import com.gauri.demo.demo.repository.DataFileRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DataAnalysisService {

    @Autowired private AIAnalysisService    aiService;
    @Autowired private DataFileRepository   fileRepository;
    @Autowired private AnalysisRepository   analysisRepository;
    @Autowired private ObjectMapper         objectMapper;

    // â”€â”€â”€ Main entry point â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    public AnalysisResponse analyzeQuery(QueryRequest request, String fileId, String userId)
            throws Exception {

        long start = System.currentTimeMillis();

        DataFile dataFile = fileRepository
                .findByIdAndCreatedBy(UUID.fromString(fileId), userId)
                .orElseThrow(() -> new IllegalArgumentException("File not found: " + fileId));

        log.info("Loaded file: {} ({} columns)", dataFile.getFilename(), dataFile.getColumnCount());

        List<ColumnInfo> columns = objectMapper.readValue(
                dataFile.getColumnsInfo(), new TypeReference<>() {});

        // FIX: was calling loadCSVData(filePath) but filePath was always null
        // Now CSVParserService saves to disk and sets filePath correctly
        List<Map<String, String>> csvData = loadCSVData(dataFile.getFilePath());
        log.info("Loaded {} rows from CSV", csvData.size());

        QueryInterpretation interp = aiService.interpretQuery(request.getQuery(), columns);
        log.info("Interpretation: type={}, op={}", interp.getQueryType(), interp.getOperation());

        Map<String, Object> result  = executeAnalysis(csvData, interp, columns);
        ChartData           chart   = buildChartData(result, interp);
        String              summary = aiService.generateSummary(interp, result);

        long executionTime = System.currentTimeMillis() - start;
        AnalysisResponse response = buildAnalysisResponse(interp, chart, summary, result, executionTime);
        saveAnalysis(response, dataFile, request.getQuery(), userId);

        return response;
    }

    public AnalysisResponse analyzeAdvancedQuery(AdvancedQueryRequest request, String userId)
            throws Exception {

        long start = System.currentTimeMillis();

        DataFile dataFile = fileRepository
                .findByIdAndCreatedBy(UUID.fromString(request.getFileId()), userId)
                .orElseThrow(() -> new IllegalArgumentException("File not found"));

        List<Map<String, String>> csvData = loadCSVData(dataFile.getFilePath());
        List<ColumnInfo> columns = objectMapper.readValue(
                dataFile.getColumnsInfo(), new TypeReference<>() {});

        if (request.getFilters() != null && !request.getFilters().isEmpty()) {
            csvData = applyFilters(csvData, request.getFilters());
            log.info("After filters: {} rows", csvData.size());
        }

        QueryInterpretation interp = aiService.interpretQuery(request.getQuery(), columns);
        Map<String, Object> result = executeAnalysis(csvData, interp, columns);

        if (request.getSortBy() != null) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> sorted = sortData(
                    (List<Map<String, Object>>) result.get("dataList"),
                    request.getSortBy(),
                    request.getSortOrder() != null ? request.getSortOrder() : "ASC");
            result.put("dataList", sorted);
        }

        if (request.getLimit() != null) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> limited =
                    ((List<Map<String, Object>>) result.get("dataList"))
                            .stream().limit(request.getLimit()).collect(Collectors.toList());
            result.put("dataList", limited);
        }

        ChartData chart   = buildChartData(result, interp);
        String    summary = aiService.generateSummary(interp, result);
        return buildAnalysisResponse(interp, chart, summary, result, System.currentTimeMillis() - start);
    }

    // â??â??â?? Load CSV from disk â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??

    private List<Map<String, String>> loadCSVData(String filePath) throws Exception {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalStateException(
                "CSV file path is not set on DataFile â?? the file may not have been saved to disk.");
        }

        List<Map<String, String>> rows = new ArrayList<>();

        // FIX: was using deprecated withFirstRecordAsHeader() â?? use builder API
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath));
             CSVParser parser = new CSVParser(reader,
                     CSVFormat.DEFAULT.builder()
                             .setHeader()
                             .setSkipHeaderRecord(true)
                             .setIgnoreEmptyLines(true)
                             .setTrim(true)
                             .build())) {

            for (CSVRecord record : parser) {
                rows.add(record.toMap());
            }
        }

        return rows;
    }

    // â??â??â?? Analysis dispatcher â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??

    private Map<String, Object> executeAnalysis(
            List<Map<String, String>> data,
            QueryInterpretation interp,
            List<ColumnInfo> columns) {

        String op = interp.getOperation() != null
                ? interp.getOperation().toUpperCase()
                : "COUNT";

        return switch (op) {
            case "SUM"      -> performSumAggregation(data, interp);
            case "AVG"      -> performAverageAggregation(data, interp);
            case "COUNT"    -> performCountAggregation(data, interp);
            case "MIN"      -> performMinAggregation(data, interp);
            case "MAX"      -> performMaxAggregation(data, interp);
            case "GROUP_BY" -> performGroupByAggregation(data, interp);
            default         -> {
                log.warn("Unknown operation '{}', defaulting to COUNT", op);
                yield performCountAggregation(data, interp);
            }
        };
    }

    // â??â??â?? Aggregations â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??â??

    private Map<String, Object> performSumAggregation(
            List<Map<String, String>> data, QueryInterpretation interp) {

        // FIX: guard against empty targetColumns â?? was causing IndexOutOfBoundsException
        if (interp.getTargetColumns() == null || interp.getTargetColumns().isEmpty()) {
            log.warn("SUM requested but no targetColumns set; falling back to COUNT");
            return performCountAggregation(data, interp);
        }

        String targetColumn = interp.getTargetColumns().get(0);
        String groupByCol   = interp.getGroupByColumn();
        Map<String, Object> result = new HashMap<>();

        if (groupByCol != null && !groupByCol.isBlank()) {
            Map<String, Double> grouped = new LinkedHashMap<>();
            for (Map<String, String> row : data) {
                String key = row.get(groupByCol);
                if (key == null) continue;
                try {
                    double val = Double.parseDouble(row.getOrDefault(targetColumn, "0"));
                    grouped.merge(key, val, Double::sum);
                } catch (NumberFormatException ignored) { /* skip */ }
            }
            result.put("type",     "bar");
            result.put("labels",   new ArrayList<>(grouped.keySet()));
            result.put("data",     new ArrayList<>(grouped.values()));
            result.put("dataList", grouped.entrySet().stream()
                    .map(e -> Map.<String, Object>of(groupByCol, e.getKey(), "sum", e.getValue()))
                    .collect(Collectors.toList()));
        } else {
            double total = data.stream().mapToDouble(row -> {
                try { return Double.parseDouble(row.getOrDefault(targetColumn, "0")); }
                catch (NumberFormatException e) { return 0; }
            }).sum();
            result.put("type",     "number");
            result.put("value",    total);
            result.put("dataList", List.of(Map.of("total", total)));
        }
        return result;
    }

    private Map<String, Object> performAverageAggregation(
            List<Map<String, String>> data, QueryInterpretation interp) {

        // FIX: guard against empty targetColumns
        if (interp.getTargetColumns() == null || interp.getTargetColumns().isEmpty()) {
            return performCountAggregation(data, interp);
        }

        String targetColumn = interp.getTargetColumns().get(0);
        String groupByCol   = interp.getGroupByColumn();
        Map<String, Object> result = new HashMap<>();

        if (groupByCol != null && !groupByCol.isBlank()) {
            Map<String, List<Double>> grouped = new LinkedHashMap<>();
            for (Map<String, String> row : data) {
                String key = row.get(groupByCol);
                if (key == null) continue;
                try {
                    double val = Double.parseDouble(row.getOrDefault(targetColumn, "0"));
                    grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(val);
                } catch (NumberFormatException ignored) { /* skip */ }
            }
            Map<String, Double> avgs = grouped.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            e -> e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0)));
            result.put("type",     "bar");
            result.put("labels",   new ArrayList<>(avgs.keySet()));
            result.put("data",     new ArrayList<>(avgs.values()));
            result.put("dataList", avgs.entrySet().stream()
                    .map(e -> Map.<String, Object>of(groupByCol, e.getKey(), "average", e.getValue()))
                    .collect(Collectors.toList()));
        } else {
            double avg = data.stream().mapToDouble(row -> {
                try { return Double.parseDouble(row.getOrDefault(targetColumn, "0")); }
                catch (NumberFormatException e) { return 0; }
            }).average().orElse(0);
            result.put("type",     "number");
            result.put("value",    avg);
            result.put("dataList", List.of(Map.of("average", avg)));
        }
        return result;
    }

    private Map<String, Object> performCountAggregation(
            List<Map<String, String>> data, QueryInterpretation interp) {

        String groupByCol = interp.getGroupByColumn();
        Map<String, Object> result = new HashMap<>();

        if (groupByCol != null && !groupByCol.isBlank()) {
            Map<String, Long> grouped = data.stream()
                    .filter(row -> row.get(groupByCol) != null)
                    .collect(Collectors.groupingBy(row -> row.get(groupByCol), Collectors.counting()));
            result.put("type",     "pie");
            result.put("labels",   new ArrayList<>(grouped.keySet()));
            result.put("data",     new ArrayList<>(grouped.values()));
            result.put("dataList", grouped.entrySet().stream()
                    .map(e -> Map.<String, Object>of(groupByCol, e.getKey(), "count", e.getValue()))
                    .collect(Collectors.toList()));
        } else {
            long count = data.size();
            result.put("type",     "number");
            result.put("value",    count);
            result.put("dataList", List.of(Map.of("count", count)));
        }
        return result;
    }

    private Map<String, Object> performMinAggregation(
            List<Map<String, String>> data, QueryInterpretation interp) {

        if (interp.getTargetColumns() == null || interp.getTargetColumns().isEmpty()) {
            return performCountAggregation(data, interp);
        }
        String targetColumn = interp.getTargetColumns().get(0);
        double min = data.stream().mapToDouble(row -> {
            try { return Double.parseDouble(row.getOrDefault(targetColumn, "")); }
            catch (NumberFormatException e) { return Double.MAX_VALUE; }
        }).filter(v -> v != Double.MAX_VALUE).min().orElse(0);

        return Map.of("type", "number", "value", min,
                      "dataList", List.of(Map.of("min", min)));
    }

    private Map<String, Object> performMaxAggregation(
            List<Map<String, String>> data, QueryInterpretation interp) {

        if (interp.getTargetColumns() == null || interp.getTargetColumns().isEmpty()) {
            return performCountAggregation(data, interp);
        }
        String targetColumn = interp.getTargetColumns().get(0);
        // FIX: was using Double.MIN_VALUE (positive near-zero), should be -Double.MAX_VALUE
        double max = data.stream().mapToDouble(row -> {
            try { return Double.parseDouble(row.getOrDefault(targetColumn, "")); }
            catch (NumberFormatException e) { return -Double.MAX_VALUE; }
        }).filter(v -> v != -Double.MAX_VALUE).max().orElse(0);

        return Map.of("type", "number", "value", max,
                      "dataList", List.of(Map.of("max", max)));
    }

    private Map<String, Object> performGroupByAggregation(
            List<Map<String, String>> data, QueryInterpretation interp) {
        return performSumAggregation(data, interp);
    }

    // â”€â”€â”€ Filter / sort helpers â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    public List<Map<String, String>> applyFilters(
            List<Map<String, String>> data, List<FilterCondition> filters) {
        return data.stream()
                .filter(row -> filters.stream().allMatch(f -> applyFilter(row, f)))
                .collect(Collectors.toList());
    }

    private boolean applyFilter(Map<String, String> row, FilterCondition filter) {
        String value = row.get(filter.getColumn());
        if (value == null) return false;
        return switch (filter.getOperator().toLowerCase()) {
            case "="        -> value.equals(filter.getValue().toString());
            case ">"        -> tryParseDouble(value) > (double) filter.getValue();
            case "<"        -> tryParseDouble(value) < (double) filter.getValue();
            case ">="       -> tryParseDouble(value) >= (double) filter.getValue();
            case "<="       -> tryParseDouble(value) <= (double) filter.getValue();
            case "contains" -> value.toLowerCase().contains(filter.getValue().toString().toLowerCase());
            case "in"       -> filter.getValues().stream().map(Object::toString).toList().contains(value);
            case "between"  -> {
                double v   = tryParseDouble(value);
                double min = (double) filter.getValues().get(0);
                double max = (double) filter.getValues().get(1);
                yield v >= min && v <= max;
            }
            default -> false;
        };
    }

    public List<Map<String, Object>> sortData(
            List<Map<String, Object>> data, String sortBy, String sortOrder) {
        if (sortBy == null || data == null) return data;
        List<Map<String, Object>> sorted = new ArrayList<>(data);
        sorted.sort((a, b) -> {
            Object va = a.get(sortBy), vb = b.get(sortBy);
            if (va == null || vb == null) return 0;
            int cmp;
            try {
                cmp = Double.compare(Double.parseDouble(va.toString()), Double.parseDouble(vb.toString()));
            } catch (NumberFormatException e) {
                cmp = va.toString().compareTo(vb.toString());
            }
            return "DESC".equalsIgnoreCase(sortOrder) ? -cmp : cmp;
        });
        return sorted;
    }

    // â”€â”€â”€ Chart builder â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    private ChartData buildChartData(Map<String, Object> result, QueryInterpretation interp) {
        ChartData chart = new ChartData();
        chart.setType((String) result.get("type"));
        chart.setTitle(generateChartTitle(interp));
        @SuppressWarnings("unchecked")
        List<String> labels = (List<String>) result.get("labels");
        @SuppressWarnings("unchecked")
        List<Object> data   = (List<Object>) result.get("data");
        chart.setLabels(labels);
        chart.setData(data);
        chart.setValue(result.get("value"));
        chart.setUnit(getUnitForOperation(interp.getOperation()));
        return chart;
    }

    private String generateChartTitle(QueryInterpretation interp) {
        String op          = interp.getOperation() != null ? interp.getOperation().toUpperCase() : "";
        String groupByCol  = interp.getGroupByColumn();   // may be null
        String targetCol   = (interp.getTargetColumns() != null && !interp.getTargetColumns().isEmpty())
                             ? interp.getTargetColumns().get(0) : "data";

        // FIX: COUNT case was NPE when groupByColumn is null
        return switch (op) {
            case "SUM"   -> "Total " + targetCol;
            case "AVG"   -> "Average " + targetCol;
            case "COUNT" -> groupByCol != null ? "Count by " + groupByCol : "Total Count";
            case "MIN"   -> "Minimum " + targetCol;
            case "MAX"   -> "Maximum " + targetCol;
            default      -> "Analysis Results";
        };
    }

    private String getUnitForOperation(String operation) {
        if (operation == null) return "";
        return switch (operation.toUpperCase()) {
            case "SUM", "AVG", "MIN", "MAX" -> "";   // unit unknown without column context
            case "COUNT"                    -> "items";
            default                         -> "";
        };
    }

    // â”€â”€â”€ Response builder â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    private AnalysisResponse buildAnalysisResponse(
            QueryInterpretation interp, ChartData chart,
            String summary, Map<String, Object> result, long executionTime) {

        AnalysisResponse response = new AnalysisResponse();
        response.setAnalysisId(UUID.randomUUID());
        response.setInterpretation(interp);
        response.setChartData(chart);
        response.setAiSummary(summary);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> tableData = (List<Map<String, Object>>) result.get("dataList");
        response.setTableData(tableData);
        response.setExecutionTimeMs(executionTime);
        response.setCreatedAt(LocalDateTime.now());

        Map<String, Object> meta = new HashMap<>();
        meta.put("interpretation_confidence",    interp.getConfidence());
        meta.put("alternative_interpretations",  interp.getAlternativeInterpretations());
        response.setMetadata(meta);

        return response;
    }

    private void saveAnalysis(AnalysisResponse resp, DataFile dataFile,
                              String query, String userId) {
        try {
            Analysis a = new Analysis();
            a.setDataFile(dataFile);
            a.setQuery(query);
            a.setQueryType(resp.getInterpretation().getQueryType());
            a.setResultData(objectMapper.writeValueAsString(resp.getChartData()));
            a.setChartData(objectMapper.writeValueAsString(resp.getChartData()));
            a.setSummary(resp.getAiSummary());
            a.setExecutionTimeMs((int) resp.getExecutionTimeMs());
            a.setCreatedAt(LocalDateTime.now());
            analysisRepository.save(a);
            log.info("Analysis saved: {}", a.getId());
        } catch (Exception e) {
            log.warn("Failed to save analysis to DB: {}", e.getMessage());
        }
    }

    // â”€â”€â”€ Public stubs â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    public AnalysisResponse getAnalysis(UUID analysisId, String userId) {
        return analysisRepository.findByIdAndUser(analysisId, userId)
                .map(a -> {
                    AnalysisResponse r = new AnalysisResponse();
                    r.setAnalysisId(a.getId());
                    r.setAiSummary(a.getSummary());
                    r.setCreatedAt(a.getCreatedAt());
                    r.setExecutionTimeMs(a.getExecutionTimeMs());
                    return r;
                })
                .orElseThrow(() -> new IllegalArgumentException("Analysis not found: " + analysisId));
    }

    public List<AnalysisSummary> getAnalysisHistory(String fileId, String userId) {
        return analysisRepository.findByFileIdAndUser(UUID.fromString(fileId), userId)
                .stream()
                .map(a -> {
                    AnalysisSummary s = new AnalysisSummary();
                    s.setAnalysisId(a.getId());
                    s.setQuery(a.getQuery());
                    s.setQueryType(a.getQueryType());
                    s.setCreatedAt(a.getCreatedAt());
                    s.setExecutionTimeMs(a.getExecutionTimeMs());
                    return s;
                })
                .collect(Collectors.toList());
    }

    public byte[] exportAnalysis(UUID analysisId, String format, String userId) throws Exception {
        AnalysisResponse resp = getAnalysis(analysisId, userId);
        if ("json".equalsIgnoreCase(format)) {
            return objectMapper.writeValueAsBytes(resp);
        }
        // CSV export â€” basic implementation
        StringBuilder sb = new StringBuilder();
        if (resp.getTableData() != null && !resp.getTableData().isEmpty()) {
            sb.append(String.join(",", resp.getTableData().get(0).keySet())).append("\n");
            for (Map<String, Object> row : resp.getTableData()) {
                sb.append(row.values().stream().map(Object::toString)
                          .collect(Collectors.joining(","))).append("\n");
            }
        }
        return sb.toString().getBytes();
    }

    private double tryParseDouble(String value) {
        try { return Double.parseDouble(value); }
        catch (NumberFormatException e) { return 0.0; }
    }
}
