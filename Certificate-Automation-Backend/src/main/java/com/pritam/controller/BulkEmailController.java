package com.pritam.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.pritam.dto.EmailDTO;
import com.pritam.entity.Event;
import com.pritam.entity.Organizer;
import com.pritam.entity.Participant;
import com.pritam.service.BulkEmailService;
import com.pritam.service.EventService;
import com.pritam.service.OrganizerService;
import com.pritam.service.ParticipantService;

import java.util.List;

@RestController
@RequestMapping("/api/emails")
@RequiredArgsConstructor
public class BulkEmailController {

    private final BulkEmailService bulkEmailService;
    private final ParticipantService participantService;
    private final EventService eventService;
    private final OrganizerService organizerService;

    // Send certificates to participants of an event
    @PostMapping("/send/{eventId}")
    public ResponseEntity<String> sendCertificates(@PathVariable("eventId") Long eventId,
                                                   @RequestBody EmailDTO eml) {

        // Get authenticated organizer
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Organizer organizer = organizerService.getOrganizerByEmail(email);

        // Fetch event and check ownership
        Event event = eventService.getEventById(eventId);
        if (!event.getOrganizer().getId().equals(organizer.getId())) {
            return ResponseEntity.status(403).body("Forbidden: You do not own this event");
        }

        // Fetch participants of the event
        List<Participant> participants = participantService.getParticipantsByEvent(event.getId());

        // Send emails
        bulkEmailService.sendCertificates(participants, eml.getSubject(), eml.getMessage());

        return ResponseEntity.ok("Certificate sending initiated");
    }
}


