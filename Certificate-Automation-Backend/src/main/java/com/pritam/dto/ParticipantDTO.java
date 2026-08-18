package com.pritam.dto;


import lombok.*;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParticipantDTO {
    private String fullName;
    private String email;
    private String phone;
    private Map<String, String> extraData; // any other columns from Excel
}

