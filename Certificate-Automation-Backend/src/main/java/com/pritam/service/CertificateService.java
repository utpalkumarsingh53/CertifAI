package com.pritam.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.qrcode.QRCodeWriter;
import com.pritam.entity.CertificateHistory;
import com.pritam.entity.CertificateTemplate;
import com.pritam.entity.Event;
import com.pritam.entity.Participant;
import com.pritam.repository.CertificateHistoryRepository;
import com.pritam.repository.CertificateTemplateRepository;
import com.pritam.repository.ParticipantRepository;

import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CertificateService {

    private final ParticipantRepository participantRepository;
    private final CertificateTemplateRepository templateRepository;
    private final CertificateHistoryRepository historyRepository;
    private final TemplateEngine templateEngine;

    // Upload template for an event
    public CertificateTemplate addTemplate(Event event, String templateName, String htmlContent) throws IOException {
        // Save template file locally
        String dir = "certificates/templates";
        Files.createDirectories(Paths.get(dir));
        String path = dir + "/event_" + event.getId() + "_" + System.currentTimeMillis() + ".html";
        Files.write(Paths.get(path), htmlContent.getBytes());

        // Create and link template
        CertificateTemplate template = new CertificateTemplate();
        template.setTemplateName(templateName);
        template.setFilePath(path);
        template.setEvent(event);

        CertificateTemplate savedTemplate = templateRepository.save(template);

        // Update event with its template
        event.setCertificateTemplate(savedTemplate);

        return savedTemplate;
    }

    // Get template for an event
    public CertificateTemplate getTemplateByEvent(Event event) throws IOException {
        return templateRepository.findByEvent(event)
                .orElseGet(() -> {
                    try {
                        // Create a default template
                        String defaultHtml = """
                            <!DOCTYPE html>
                            <html>
                            <head><meta charset="UTF-8"/><title>Certificate</title></head>
                            <body>
                            <h1>Certificate of Participation</h1>
                            <p>Name: [[${name}]]</p>
                            <p>Event: [[${event}]]</p>
                            <p>Organizer: [[${organizer}]]</p>
                            <p>Date: [[${date}]]</p>
                            <img src="[[${qrPath}]]" width="100" height="100"/>
                            </body>
                            </html>
                            """;

                        // Save default template file
                        String dir = "certificates/templates";
                        Files.createDirectories(Paths.get(dir));
                        String path = dir + "/event_" + event.getId() + "_default.html";
                        Files.write(Paths.get(path), defaultHtml.getBytes());

                        // Create CertificateTemplate entity
                        CertificateTemplate template = new CertificateTemplate();
                        template.setTemplateName("Default Template");
                        template.setFilePath(path);
                        template.setEvent(event);

                        CertificateTemplate savedTemplate = templateRepository.save(template);

                        // Update event with template
                        event.setCertificateTemplate(savedTemplate);

                        return savedTemplate;
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to create default certificate template", e);
                    }
                });
    }


//     Generate certificates for all participants of an event
    public void generateCertificates(Event event) throws Exception {

        // --- 1. Create folders if not exist ---
        new File("certificates/pdf").mkdirs();
        new File("certificates/qrcodes").mkdirs();

        // --- 2. Fetch participants ---
        List<Participant> participants = participantRepository.findByEventId(event.getId());
        if (participants.isEmpty()) return;

        // --- 3. Get certificate template ---
        CertificateTemplate template = templateRepository.findByEvent(event)
                .orElseGet(() -> {
                    try {
                        // Create default HTML template
                        String defaultHtml = """
                            <!DOCTYPE html>
                            <html>
                            <head><meta charset="UTF-8"><title>Certificate</title></head>
                            <body>
                            <h1>Certificate of Participation</h1>
                            <p>Name: [[${name}]]</p>
                            <p>Event: [[${event}]]</p>
                            <p>Organizer: [[${organizer}]]</p>
                            <p>Date: [[${date}]]</p>
                            <img src="[[${qrPath}]]" width="100" height="100"/>
                            </body>
                            </html>
                            """;

                        // Save template file
                        String dir = "certificates/templates";
                        Files.createDirectories(Paths.get(dir));
                        String path = dir + "/event_" + event.getId() + "_default.html";
                        Files.write(Paths.get(path), defaultHtml.getBytes());

                        // Create CertificateTemplate entity
                        CertificateTemplate defaultTemplate = new CertificateTemplate();
                        defaultTemplate.setTemplateName("Default Template");
                        defaultTemplate.setFilePath(path);
                        defaultTemplate.setEvent(event);

                        CertificateTemplate savedTemplate = templateRepository.save(defaultTemplate);

                        // Update event
                        event.setCertificateTemplate(savedTemplate);

                        return savedTemplate;
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to create default certificate template", e);
                    }
                });
        // --- 4. Generate certificates ---
        for (Participant p : participants) {
            if (!"PENDING".equals(p.getStatus())) continue;

            // --- 4a. Generate QR code ---
            String qrContent = "http://127.0.0.1:9999/api/verify/" + p.getCertificateUuid();
            String qrPath = "certificates/qrcodes/" + p.getCertificateUuid() + ".png";
            BitMatrix matrix = new QRCodeWriter().encode(qrContent, BarcodeFormat.QR_CODE, 100, 100);
            MatrixToImageWriter.writeToPath(matrix, "PNG", Paths.get(qrPath));

            // --- 4b. Prepare Thymeleaf context ---
            Context context = new Context();
            context.setVariable("name", p.getFullName());
            context.setVariable("event", event.getEventName());
            context.setVariable("organizer", event.getOrganizer().getName());
            context.setVariable("date", event.getEventDate().toString());
            context.setVariable("qrPath", qrPath);

            String htmlContent = templateEngine.process("certificate-template", context);

            // --- 4c. Generate PDF ---
            String pdfPath = "certificates/pdf/" + p.getCertificateUuid() + ".pdf";
            try (FileOutputStream os = new FileOutputStream(pdfPath)) {
                ITextRenderer renderer = new ITextRenderer();
                renderer.setDocumentFromString(htmlContent);
                renderer.layout();
                renderer.createPDF(os);
            }

            // --- 4d. Update participant ---
            p.setCertificatePath(pdfPath);
            p.setStatus("GENERATED");
            participantRepository.save(p);

            // --- 4e. Save certificate history ---
            historyRepository.save(CertificateHistory.builder()
                    .participant(p)
                    .status("GENERATED")
                    .build());
        }
    }
}


//public void generateCertificates(Event event) throws Exception {
//
//    // --- 1️⃣ Create folders if not exist ---
//    new File("certificates/pdf").mkdirs();
//    new File("certificates/qrcodes").mkdirs();
//
//    // --- 2️⃣ Fetch participants for the event ---
//    List<Participant> participants = participantRepository.findByEventId(event.getId());
//    if (participants.isEmpty()) return;
//
//    // --- 3️⃣ Use the default template in resources/templates/certificate-template.html ---
//    CertificateTemplate template = templateRepository.findByEvent(event)
//            .orElseThrow(() -> new RuntimeException("Certificate template not found for event"));
//
//    // --- 4️⃣ Generate certificates ---
//    for (Participant p : participants) {
//        if (!"PENDING".equals(p.getStatus())) continue;
//
//        // --- 4a. Generate QR code ---
//        String qrContent = "http://127.0.0.1:9999/api/verify/" + p.getCertificateUuid();
//        String qrPath = "certificates/qrcodes/" + p.getCertificateUuid() + ".png";
//        BitMatrix matrix = new QRCodeWriter().encode(qrContent, BarcodeFormat.QR_CODE, 100, 100);
//        MatrixToImageWriter.writeToPath(matrix, "PNG", Paths.get(qrPath));
//
//        // --- 4b. Prepare Thymeleaf context ---
//        Context context = new Context();
//        context.setVariable("name", p.getFullName());
//        context.setVariable("event", event.getEventName());
//        context.setVariable("organizer", event.getOrganizer().getName());
//        context.setVariable("date", event.getEventDate().toString());
//        context.setVariable("qrPath", qrPath); // full path to QR code image
//
//        // --- 4c. Process template ---
//        String htmlContent = templateEngine.process("certificate-template", context);
//
//        // --- 4d. Generate PDF ---
//        String pdfPath = "certificates/pdf/" + p.getCertificateUuid() + ".pdf";
//        try (FileOutputStream os = new FileOutputStream(pdfPath)) {
//            ITextRenderer renderer = new ITextRenderer();
//            renderer.setDocumentFromString(htmlContent);
//            renderer.layout();
//            renderer.createPDF(os);
//        }
//
//        // --- 4e. Update participant ---
//        p.setCertificatePath(pdfPath);
//        p.setStatus("GENERATED");
//        participantRepository.save(p);
//
//        // --- 4f. Save certificate history ---
//        historyRepository.save(CertificateHistory.builder()
//                .participant(p)
//                .status("GENERATED")
//                .action("GENERATED")
//                .build());
//    }
//}



