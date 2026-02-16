package com.dataset.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InsertRecordResponse {
    private String message;
    private String dataset;
    private Long recordId;
}
