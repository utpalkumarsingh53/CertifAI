package com.pritam.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "certificate_templates")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class CertificateTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String templateName;

    private String filePath; // path where template image/PDF is stored
    
    @Builder.Default
    private LocalDateTime uploadedAt = LocalDateTime.now();

    // relationships
    @OneToOne
    @JoinColumn(name = "event_id")
    @JsonBackReference // child side of Event → CertificateTemplate
    private Event event;
}
