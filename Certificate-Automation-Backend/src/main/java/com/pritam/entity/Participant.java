package com.pritam.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "participants")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Participant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;

    private String email;
    
    private String certificateUuid; // unique id for certificate verification


    private String phone;

    private String certificatePath; // generated certificate file path

    private String status; // PENDING, SENT, FAILED
    
    @Builder.Default
    private LocalDateTime uploadedAt = LocalDateTime.now();

    // relationships
    @ManyToOne
    @JoinColumn(name = "event_id")
    @JsonBackReference 
    private Event event;

    // getters & setters
}

