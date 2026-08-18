package com.pritam.dto;


import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadResultDTO {
    private int totalRows;
    private int successCount;
    private int failedCount;
    private List<RowErrorDTO> errors; // first N errors
}

