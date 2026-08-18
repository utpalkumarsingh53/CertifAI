package com.pritam.service;

import org.springframework.stereotype.Service;

import com.pritam.entity.Participant;
import com.pritam.repository.ParticipantRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CertificateVerificationService {

    private final ParticipantRepository participantRepository;

    public Participant verifyCertificate(String uuid) {
        return participantRepository.findByCertificateUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Certificate not found or invalid"));
    }
}

