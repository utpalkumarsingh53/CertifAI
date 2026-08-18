package com.pritam.controller;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.pritam.dto.EventDTO;
import com.pritam.entity.Event;
import com.pritam.entity.Participant;
import com.pritam.entity.Organizer;
import com.pritam.service.EventService;
import com.pritam.service.ParticipantService;
import com.pritam.service.OrganizerService;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;
    private final ParticipantService participantService;
    private final OrganizerService organizerService;

    // 1️⃣ Add event (only logged-in organizer)
    @PostMapping("/add")
    public ResponseEntity<Event> addEvent(@RequestBody EventDTO dto) {
        // get currently authenticated organizer from JWT
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Organizer organizer = organizerService.getOrganizerByEmail(email);

        Event event = eventService.addEvent(dto, organizer);
        return ResponseEntity.ok(event);
    }

    // 2️⃣ List all events for the logged-in organizer
    @GetMapping("/my-events")
    public ResponseEntity<List<Event>> getMyEvents() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Organizer organizer = organizerService.getOrganizerByEmail(email);

        List<Event> events = eventService.getEventsByOrganizer(organizer.getId());
        return ResponseEntity.ok(events);
    }

    // 3️⃣ List all participants for a specific event (organizer must be owner)
    @GetMapping("/{eventId}/participants")
    public ResponseEntity<List<Participant>> getParticipantsByEvent(@PathVariable("eventId") Long eventId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Organizer organizer = organizerService.getOrganizerByEmail(email);

        // optional: verify that this organizer owns the event
        Event event = eventService.getEventById(eventId);
        if (!event.getOrganizer().getId().equals(organizer.getId())) {
            return ResponseEntity.status(403).build(); // forbidden
        }

        List<Participant> participants = participantService.getParticipantsByEvent(event.getId());
        return ResponseEntity.ok(participants);
    }

    // 4️⃣ Public API: list all ongoing events (accessible by anyone)
    @GetMapping("/ongoing")
    public ResponseEntity<List<Event>> getOngoingEvents() {
        List<Event> ongoingEvents = eventService.getAllEvents();
        return ResponseEntity.ok(ongoingEvents);
    }
}


