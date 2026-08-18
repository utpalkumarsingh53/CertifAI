package com.pritam.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.pritam.entity.CertificateHistory;
import com.pritam.entity.Participant;

import java.util.List;

public interface CertificateHistoryRepository extends JpaRepository<CertificateHistory, Long> {
    List<CertificateHistory> findByParticipant(Participant participant);
}

