package com.dataset.api.controller;

import com.dataset.api.dto.InsertRecordResponse;
import com.dataset.api.dto.QueryResponse;
import com.dataset.api.service.DatasetService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DatasetController.class)
class DatasetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DatasetService datasetService;

    @Test
    void testInsertRecord_Success() throws Exception {
        Map<String, Object> record = new HashMap<>();
        record.put("id", 1);
        record.put("name", "John Doe");
        record.put("age", 30);
        record.put("department", "Engineering");

        InsertRecordResponse response = new InsertRecordResponse(
            "Record added successfully",
            "employee_dataset",
            1L
        );

        when(datasetService.insertRecord(eq("employee_dataset"), any())).thenReturn(response);

        mockMvc.perform(post("/api/dataset/employee_dataset/record")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(record)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Record added successfully"))
                .andExpect(jsonPath("$.dataset").value("employee_dataset"))
                .andExpect(jsonPath("$.recordId").value(1));
    }

    @Test
    void testQueryDataset_WithGroupBy() throws Exception {
        Map<String, List<Map<String, Object>>> groupedData = new HashMap<>();
        
        List<Map<String, Object>> engineeringList = new ArrayList<>();
        Map<String, Object> record1 = new HashMap<>();
        record1.put("id", 1);
        record1.put("name", "John Doe");
        record1.put("age", 30);
        record1.put("department", "Engineering");
        engineeringList.add(record1);
        
        groupedData.put("Engineering", engineeringList);

        QueryResponse response = new QueryResponse();
        response.setGroupedRecords(groupedData);

        when(datasetService.queryDataset(eq("employee_dataset"), eq("department"), isNull(), isNull()))
            .thenReturn(response);

        mockMvc.perform(get("/api/dataset/employee_dataset/query")
                .param("groupBy", "department"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupedRecords.Engineering").isArray());
    }

    @Test
    void testQueryDataset_WithSortBy() throws Exception {
        List<Map<String, Object>> sortedList = new ArrayList<>();
        
        Map<String, Object> record1 = new HashMap<>();
        record1.put("id", 2);
        record1.put("name", "Jane Smith");
        record1.put("age", 25);
        record1.put("department", "Engineering");
        sortedList.add(record1);

        QueryResponse response = new QueryResponse();
        response.setSortedRecords(sortedList);

        when(datasetService.queryDataset(eq("employee_dataset"), isNull(), eq("age"), eq("asc")))
            .thenReturn(response);

        mockMvc.perform(get("/api/dataset/employee_dataset/query")
                .param("sortBy", "age")
                .param("order", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sortedRecords").isArray())
                .andExpect(jsonPath("$.sortedRecords[0].age").value(25));
    }
}
