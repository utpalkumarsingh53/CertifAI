package com.pritam.controller;


import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.pritam.dto.UploadResultDTO;
import com.pritam.entity.Event;
import com.pritam.entity.Organizer;
import com.pritam.entity.Participant;
import com.pritam.service.EventService;
import com.pritam.service.OrganizerService;
import com.pritam.service.ParticipantService;
import org.springframework.security.core.Authentication;
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class ParticipantController {

    private final ParticipantService participantService;
    private final OrganizerService organizerService;
    private final EventService eventService;

    @PostMapping("/{eventId}/upload")
    public ResponseEntity<UploadResultDTO> uploadParticipants(
            @PathVariable("eventId") Long eventId,
            @RequestParam("file") MultipartFile file
    ) throws Exception {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Organizer organizer = organizerService.getOrganizerByEmail(email);

//        Event event = eventService.getEventById(eventId);
//        if (!event.getOrganizer().getId().equals(organizer.getId())) {
//            return ResponseEntity.status(403).build(); // forbidden
//        }

        UploadResultDTO result = participantService.uploadParticipants(file, eventId);
        return ResponseEntity.ok(result);
    }

    // 2️⃣ List participants for an event (only organizer who owns the event)
    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<Participant>> getParticipantsByEvent(@PathVariable("eventId") Long eventId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Organizer organizer = organizerService.getOrganizerByEmail(email);

        Event event = eventService.getEventById(eventId);
        if (!event.getOrganizer().getId().equals(organizer.getId())) {
            return ResponseEntity.status(403).build(); // forbidden
        }

        List<Participant> participants = participantService.getParticipantsByEvent(event.getId());
        return ResponseEntity.ok(participants);
    }
}

