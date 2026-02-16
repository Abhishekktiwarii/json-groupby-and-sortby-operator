package com.dataset.api.service;

import com.dataset.api.dto.InsertRecordResponse;
import com.dataset.api.dto.QueryResponse;
import com.dataset.api.entity.DatasetRecord;
import com.dataset.api.exception.DatasetNotFoundException;
import com.dataset.api.exception.InvalidQueryParameterException;
import com.dataset.api.repository.DatasetRecordRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DatasetServiceImplTest {

    @Mock
    private DatasetRecordRepository repository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private DatasetServiceImpl datasetService;

    private Map<String, Object> sampleRecord;
    private DatasetRecord datasetRecord;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        datasetService = new DatasetServiceImpl(repository, objectMapper);

        sampleRecord = new HashMap<>();
        sampleRecord.put("id", 1);
        sampleRecord.put("name", "John Doe");
        sampleRecord.put("age", 30);
        sampleRecord.put("department", "Engineering");

        datasetRecord = new DatasetRecord();
        datasetRecord.setId(1L);
        datasetRecord.setDatasetName("employee_dataset");
    }

    @Test
    void testInsertRecord_Success() throws Exception {
        when(repository.save(any(DatasetRecord.class))).thenReturn(datasetRecord);

        InsertRecordResponse response = datasetService.insertRecord("employee_dataset", sampleRecord);

        assertNotNull(response);
        assertEquals("Record added successfully", response.getMessage());
        assertEquals("employee_dataset", response.getDataset());
        assertEquals(1L, response.getRecordId());
        verify(repository, times(1)).save(any(DatasetRecord.class));
    }

    @Test
    void testQueryDataset_NoRecordsFound() {
        when(repository.findByDatasetName("nonexistent")).thenReturn(Collections.emptyList());

        assertThrows(DatasetNotFoundException.class, () -> 
            datasetService.queryDataset("nonexistent", null, null, null));
    }

    @Test
    void testQueryDataset_GroupBy() throws Exception {
        List<DatasetRecord> records = createSampleDatasetRecords();
        when(repository.findByDatasetName("employee_dataset")).thenReturn(records);

        QueryResponse response = datasetService.queryDataset("employee_dataset", "department", null, null);

        assertNotNull(response);
        assertNotNull(response.getGroupedRecords());
        assertTrue(response.getGroupedRecords().containsKey("Engineering"));
        assertEquals(2, response.getGroupedRecords().get("Engineering").size());
    }

    @Test
    void testQueryDataset_SortBy() throws Exception {
        List<DatasetRecord> records = createSampleDatasetRecords();
        when(repository.findByDatasetName("employee_dataset")).thenReturn(records);

        QueryResponse response = datasetService.queryDataset("employee_dataset", null, "age", "asc");

        assertNotNull(response);
        assertNotNull(response.getSortedRecords());
        assertEquals(3, response.getSortedRecords().size());
        assertEquals(25, response.getSortedRecords().get(0).get("age"));
    }

    @Test
    void testQueryDataset_InvalidGroupByField() throws Exception {
        List<DatasetRecord> records = createSampleDatasetRecords();
        when(repository.findByDatasetName("employee_dataset")).thenReturn(records);

        assertThrows(InvalidQueryParameterException.class, () -> 
            datasetService.queryDataset("employee_dataset", "invalidField", null, null));
    }

    private List<DatasetRecord> createSampleDatasetRecords() throws Exception {
        List<DatasetRecord> records = new ArrayList<>();

        Map<String, Object> record1 = new HashMap<>();
        record1.put("id", 1);
        record1.put("name", "John Doe");
        record1.put("age", 30);
        record1.put("department", "Engineering");

        Map<String, Object> record2 = new HashMap<>();
        record2.put("id", 2);
        record2.put("name", "Jane Smith");
        record2.put("age", 25);
        record2.put("department", "Engineering");

        Map<String, Object> record3 = new HashMap<>();
        record3.put("id", 3);
        record3.put("name", "Alice Brown");
        record3.put("age", 28);
        record3.put("department", "Marketing");

        DatasetRecord dr1 = new DatasetRecord();
        dr1.setId(1L);
        dr1.setDatasetName("employee_dataset");
        dr1.setJsonData(objectMapper.writeValueAsString(record1));

        DatasetRecord dr2 = new DatasetRecord();
        dr2.setId(2L);
        dr2.setDatasetName("employee_dataset");
        dr2.setJsonData(objectMapper.writeValueAsString(record2));

        DatasetRecord dr3 = new DatasetRecord();
        dr3.setId(3L);
        dr3.setDatasetName("employee_dataset");
        dr3.setJsonData(objectMapper.writeValueAsString(record3));

        records.add(dr1);
        records.add(dr2);
        records.add(dr3);

        return records;
    }
}
