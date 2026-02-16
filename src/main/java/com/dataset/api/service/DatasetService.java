package com.dataset.api.service;

import com.dataset.api.dto.InsertRecordResponse;
import com.dataset.api.dto.QueryResponse;

import java.util.Map;

public interface DatasetService {
    
    InsertRecordResponse insertRecord(String datasetName, Map<String, Object> record);
    
    QueryResponse queryDataset(String datasetName, String groupBy, String sortBy, String order);
}
