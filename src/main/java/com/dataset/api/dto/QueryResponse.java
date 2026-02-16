package com.dataset.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QueryResponse {
    private Map<String, List<Map<String, Object>>> groupedRecords;
    private List<Map<String, Object>> sortedRecords;
}
