package com.pritam.dto;


import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizerLoginDTO {
    private String email;
    private String password;
}

