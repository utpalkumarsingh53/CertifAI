package com.pritam.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.pritam.entity.Organizer;

import java.util.Optional;

public interface OrganizerRepository extends JpaRepository<Organizer, Long> {
    Optional<Organizer> findByEmail(String email);
}
