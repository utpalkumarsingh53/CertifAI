package com.pritam.dto;


import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventDTO {
    private String eventName;
    private String description;
    private LocalDate eventDate;    
}

