package com.pritam.service;


import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.pritam.dto.OrganizerLoginDTO;
import com.pritam.dto.OrganizerRegisterDTO;
import com.pritam.entity.Organizer;
import com.pritam.repository.OrganizerRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrganizerService {
	private final PasswordEncoder passwordEncoder;
    private final OrganizerRepository organizerRepository;

    public Organizer registerOrganizer(OrganizerRegisterDTO dto) {
        // check if email already exists
        Optional<Organizer> existing = organizerRepository.findByEmail(dto.getEmail());
        if (existing.isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        // create organizer with hashed password
        Organizer organizer = Organizer.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword())) // ✅ hash password
                .build();

        return organizerRepository.save(organizer);
    }

    // Login organizer
    public Organizer loginOrganizer(OrganizerLoginDTO dto) {
        Organizer organizer = organizerRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("Organizer not found"));

        // compare raw password with hashed password
        if (!passwordEncoder.matches(dto.getPassword(), organizer.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        return organizer;
    }

    // Fetch organizer by email (used for JWT)
    public Organizer getOrganizerByEmail(String email) {
        return organizerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Organizer not found"));
    }
    
        

    
}

