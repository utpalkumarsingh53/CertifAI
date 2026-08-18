package com.pritam.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.pritam.entity.CertificateTemplate;
import com.pritam.entity.Event;

import java.util.Optional;

public interface CertificateTemplateRepository extends JpaRepository<CertificateTemplate, Long> {
    Optional<CertificateTemplate> findByEvent(Event event);
}

