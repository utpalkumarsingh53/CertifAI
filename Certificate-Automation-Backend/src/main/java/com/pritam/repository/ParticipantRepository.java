package com.pritam.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.pritam.entity.Event;
import com.pritam.entity.Participant;

import java.util.List;
import java.util.Optional;

public interface ParticipantRepository extends JpaRepository<Participant, Long> {
    boolean existsByEventAndEmail(Event event, String email);

    List<Participant> findByEventId(Long eventId);

    Optional<Participant> findByCertificateUuid(String uuid);
}
