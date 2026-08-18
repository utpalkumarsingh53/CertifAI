package com.pritam.dto;



import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizerRegisterDTO {
    private String name;
    private String email;
    private String password;
}

