package com.pritam.controller;

import lombok.RequiredArgsConstructor;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.pritam.entity.CertificateTemplate;
import com.pritam.entity.Event;
import com.pritam.entity.Organizer;
import com.pritam.service.CertificateService;
import com.pritam.service.EventService;
import com.pritam.service.OrganizerService;

@RestController
@RequestMapping("/api/certificates")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;
    private final EventService eventService;
    private final OrganizerService organizerService;

    // 1️⃣ Generate certificates for an event (organizer only)
    @PostMapping("/events/{eventId}/generate")
    public ResponseEntity<String> generateCertificates(@PathVariable("eventId") Long eventId) throws Exception {
        Organizer organizer = getAuthenticatedOrganizer();
        Event event = eventService.getEventById(eventId);

        // check ownership
        if (!event.getOrganizer().getId().equals(organizer.getId())) {
            return ResponseEntity.status(403).body("Forbidden");
        }

        certificateService.generateCertificates(event);
        return ResponseEntity.ok("Certificates generated successfully");
    }

    // 2️⃣ Upload certificate template (organizer only)
    @PostMapping("/events/{eventId}/upload")
    public ResponseEntity<CertificateTemplate> uploadTemplate(
            @PathVariable("eventId") Long eventId,
            @RequestParam("template") String templateName,
            @RequestBody String htmlContent) throws IOException {

        Organizer organizer = getAuthenticatedOrganizer();
        Event event = eventService.getEventById(eventId);

        if (!event.getOrganizer().getId().equals(organizer.getId())) {
            return ResponseEntity.status(403).build();
        }

        CertificateTemplate template = certificateService.addTemplate(event, templateName, htmlContent);
        return ResponseEntity.ok(template);
    }

    // 3️⃣ Get certificate template (organizer only)
    @GetMapping("/events/{eventId}")
    public ResponseEntity<CertificateTemplate> getTemplate(@PathVariable Long eventId) throws IOException {
        Organizer organizer = getAuthenticatedOrganizer();
        Event event = eventService.getEventById(eventId);

        if (!event.getOrganizer().getId().equals(organizer.getId())) {
            return ResponseEntity.status(403).build();
        }

        CertificateTemplate template = certificateService.getTemplateByEvent(event);
        return ResponseEntity.ok(template);
    }

    // Helper method to get authenticated organizer from JWT
    private Organizer getAuthenticatedOrganizer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return organizerService.getOrganizerByEmail(email);
    }
}
