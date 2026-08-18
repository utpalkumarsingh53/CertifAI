package com.pritam.service;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.pritam.entity.Participant;

import jakarta.mail.internet.MimeMessage;
import java.io.File;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BulkEmailService {

    private final JavaMailSender mailSender;

    public void sendCertificates(List<Participant> participants, String subject, String messageBody) {
        for (Participant p : participants) {
            if (!"GENERATED".equals(p.getStatus())) continue; // only send generated certificates

            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true);

                helper.setTo(p.getEmail());
                helper.setSubject(subject);
                helper.setText(messageBody, true); // true = HTML

                // Attach PDF
                FileSystemResource file = new FileSystemResource(new File(p.getCertificatePath()));
                helper.addAttachment("Certificate.pdf", file);

                mailSender.send(message);

                // Update participant status
                p.setStatus("SENT");

            } catch (Exception e) {
                e.printStackTrace();
                p.setStatus("FAILED");
            }
        }
    }
}

