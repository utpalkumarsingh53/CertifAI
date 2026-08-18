package com.pritam.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import com.pritam.entity.Participant;
import com.pritam.service.CertificateVerificationService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/api/verify")
@RequiredArgsConstructor
public class CertificateVerificationController {

    private final CertificateVerificationService verificationService;

    @GetMapping("/{uuid}")
    public String verify(@PathVariable("uuid") String uuid,  Model model) {
        try {
            Participant participant = verificationService.verifyCertificate(uuid);

           
            model.addAttribute("participant", participant.getFullName());
            model.addAttribute("email", participant.getEmail());
            model.addAttribute("event", participant.getEvent().getEventName());
            model.addAttribute("date", participant.getEvent().getEventDate());
            model.addAttribute("status", "Valid");
            return "certi-temp";
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "INVALID");
            response.put("message", e.getMessage());

            return "data";
        }
    }
}
