package com.pritam.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RowErrorDTO {
    private int rowNumber;
    private String message;
}
