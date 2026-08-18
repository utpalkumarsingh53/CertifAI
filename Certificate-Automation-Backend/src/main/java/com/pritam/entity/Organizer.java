package com.pritam.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "organizers")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class Organizer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;  // will hash later
    
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    // relationships
    @OneToMany(mappedBy = "organizer", cascade = CascadeType.ALL)
    @JsonManagedReference // parent side of Organizer → Event
    private List<Event> events;
}
