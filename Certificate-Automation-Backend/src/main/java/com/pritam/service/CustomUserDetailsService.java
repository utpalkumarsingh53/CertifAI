package com.pritam.service;


import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import com.pritam.entity.Organizer;
import com.pritam.repository.OrganizerRepository;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final OrganizerRepository organizerRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Organizer org = organizerRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Organizer not found: " + username));
        // no roles yet, empty authorities
        return User.builder()
                .username(org.getEmail())
                .password(org.getPassword())
                .authorities(Collections.emptyList())
                .build();
    }
}

