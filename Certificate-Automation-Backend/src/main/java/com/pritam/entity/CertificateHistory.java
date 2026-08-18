package com.pritam.entity;

import java.time.LocalDateTime;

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
@Table(name = "certificate_history")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class CertificateHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action; // GENERATED, SENT_EMAIL, SENT_WHATSAPP
    private String status; // SUCCESS, FAILED

    private LocalDateTime timestamp = LocalDateTime.now();

    // relationships
    @ManyToOne
    @JoinColumn(name = "participant_id")
    @JsonBackReference // child side of Participant → CertificateHistory
    private Participant participant;
}
