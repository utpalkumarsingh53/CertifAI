package com.pritam.controller;


import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.AuthenticationException;
import com.pritam.dto.OrganizerLoginDTO;
import com.pritam.dto.OrganizerRegisterDTO;
import com.pritam.entity.Organizer;
import com.pritam.service.OrganizerService;
import com.pritam.util.JwtUtil;
@RestController
@RequestMapping("/api/organizers")
@RequiredArgsConstructor
public class OrganizerController {

    private final OrganizerService organizerService;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    // Register + return JWT
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody OrganizerRegisterDTO dto) {
        // register organizer
        Organizer organizer = organizerService.registerOrganizer(dto);

        // generate token
        String token = jwtUtil.generateToken(organizer.getEmail());

        // remove password before returning
        organizer.setPassword(null);

        // return token + organizer info
        return ResponseEntity.ok(Map.of(
                "token", token,
                "organizer", organizer
        ));
    }

    // Login + return JWT
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody OrganizerLoginDTO dto) {
        try {
            // authenticate using Spring Security
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
            );

            // fetch organizer info
            Organizer organizer = organizerService.getOrganizerByEmail(dto.getEmail());
            organizer.setPassword(null);

            // generate token
            String token = jwtUtil.generateToken(dto.getEmail());

            // return token + organizer info
            return ResponseEntity.ok(Map.of(
                    "token", token,
                    "organizer", organizer
            ));

        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }
    }
}
