package com.pritam.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.pritam.entity.Event;
import com.pritam.entity.Organizer;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByOrganizer(Organizer organizer);
    List<Event> findByOrganizerId(Long organizerId);
}

