package com.dataset.api.service;

import com.dataset.api.dto.InsertRecordResponse;
import com.dataset.api.dto.QueryResponse;
import com.dataset.api.entity.DatasetRecord;
import com.dataset.api.exception.DatasetNotFoundException;
import com.dataset.api.exception.InvalidJsonException;
import com.dataset.api.exception.InvalidQueryParameterException;
import com.dataset.api.repository.DatasetRecordRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DatasetServiceImpl implements DatasetService {

    private final DatasetRecordRepository repository;
    private final ObjectMapper objectMapper;

    /**
     * Insert record into dataset
     */
    @Override
    @Transactional
    public InsertRecordResponse insertRecord(String datasetName, Map<String, Object> record) {

        if (datasetName == null || datasetName.isBlank()) {
            throw new InvalidQueryParameterException("Dataset name cannot be empty");
        }

        try {
            String jsonData = objectMapper.writeValueAsString(record);

            DatasetRecord datasetRecord = new DatasetRecord();
            datasetRecord.setDatasetName(datasetName);
            datasetRecord.setJsonData(jsonData);

            DatasetRecord saved = repository.save(datasetRecord);

            return new InsertRecordResponse(
                    "Record added successfully",
                    datasetName,
                    saved.getId()
            );

        } catch (JsonProcessingException e) {
            throw new InvalidJsonException("Invalid JSON format: " + e.getMessage());
        }
    }

    /**
     * Query dataset with optional grouping and sorting
     */
    @Override
    @Transactional(readOnly = true)
    public QueryResponse queryDataset(String datasetName, String groupBy, String sortBy, String order) {

        List<DatasetRecord> records = repository.findByDatasetName(datasetName);

        if (records == null || records.isEmpty()) {
            throw new DatasetNotFoundException("No records found for dataset: " + datasetName);
        }

        List<Map<String, Object>> parsedRecords = parseRecords(records);

        QueryResponse response = new QueryResponse();

        boolean hasGroupBy = groupBy != null && !groupBy.isBlank();
        boolean hasSortBy = sortBy != null && !sortBy.isBlank();

        if (hasGroupBy) {
            response.setGroupedRecords(groupRecords(parsedRecords, groupBy));
        }

        if (hasSortBy) {
            response.setSortedRecords(sortRecords(parsedRecords, sortBy, order));
        }

        // default: return all records if no filter provided
        if (!hasGroupBy && !hasSortBy) {
            response.setSortedRecords(parsedRecords);
        }

        return response;
    }

    /**
     * Convert stored JSON string → Map
     */
    private List<Map<String, Object>> parseRecords(List<DatasetRecord> records) {

        return records.stream()
                .map(record -> {
                    try {
                        return objectMapper.readValue(
                                record.getJsonData(),
                                new TypeReference<Map<String, Object>>() {}
                        );
                    } catch (JsonProcessingException e) {
                        throw new InvalidJsonException("Failed to parse stored JSON: " + e.getMessage());
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * Group records by field
     */
    private Map<String, List<Map<String, Object>>> groupRecords(
            List<Map<String, Object>> records,
            String groupBy
    ) {

        return records.stream()
                .collect(Collectors.groupingBy(
                        record -> {
                            Object value = record.get(groupBy);

                            if (value == null) {
                                throw new InvalidQueryParameterException(
                                        "Field '" + groupBy + "' not found in some records"
                                );
                            }

                            return String.valueOf(value);
                        },
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }

    /**
     * Sort records by field
     */
    private List<Map<String, Object>> sortRecords(
            List<Map<String, Object>> records,
            String sortBy,
            String order
    ) {

        boolean ascending = order == null || order.equalsIgnoreCase("asc");

        return records.stream()
                .sorted((r1, r2) -> {

                    Object v1 = r1.get(sortBy);
                    Object v2 = r2.get(sortBy);

                    if (v1 == null || v2 == null) {
                        throw new InvalidQueryParameterException(
                                "Field '" + sortBy + "' not found in some records"
                        );
                    }

                    int comparison = compareValues(v1, v2);
                    return ascending ? comparison : -comparison;
                })
                .collect(Collectors.toList());
    }

    /**
     * Compare values safely
     */
    @SuppressWarnings("unchecked")
    private int compareValues(Object v1, Object v2) {

        // numeric comparison
        if (v1 instanceof Number && v2 instanceof Number) {
            return Double.compare(
                    ((Number) v1).doubleValue(),
                    ((Number) v2).doubleValue()
            );
        }

        // same type comparable comparison
        if (v1 instanceof Comparable<?> && v1.getClass().equals(v2.getClass())) {
            return ((Comparable<Object>) v1).compareTo(v2);
        }

        // fallback string comparison
        return String.valueOf(v1).compareTo(String.valueOf(v2));
    }
}
