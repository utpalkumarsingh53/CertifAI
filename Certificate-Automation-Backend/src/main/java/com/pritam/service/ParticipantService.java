package com.pritam.service;


import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.pritam.dto.RowErrorDTO;
import com.pritam.dto.UploadResultDTO;
import com.pritam.entity.Event;
import com.pritam.entity.Participant;
import com.pritam.repository.EventRepository;
import com.pritam.repository.ParticipantRepository;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ParticipantService {

    private final ParticipantRepository participantRepository;
    private final EventRepository eventRepository;

    public UploadResultDTO uploadParticipants(MultipartFile file, Long eventId) throws Exception {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        List<RowErrorDTO> errors = new ArrayList<>();
        List<Participant> participantsToSave = new ArrayList<>();
        int totalRows = 0;

        try (InputStream is = file.getInputStream(); Workbook workbook = WorkbookFactory.create(is)) {
            Sheet sheet = workbook.getSheetAt(0);

            if (sheet == null) throw new RuntimeException("No sheet found");

            // header mapping
            Row headerRow = sheet.getRow(0);
            Map<Integer, String> colMap = new HashMap<>();
            for (Cell cell : headerRow) {
                colMap.put(cell.getColumnIndex(), cell.getStringCellValue().trim().toLowerCase());
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                totalRows++;
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String name = getCellValue(row, colMap, "name");
                String email = getCellValue(row, colMap, "email");
                String phone = getCellValue(row, colMap, "phone");

                if (name.isEmpty()) { errors.add(new RowErrorDTO(i + 1, "Name required")); continue; }
                if (email.isEmpty()) { errors.add(new RowErrorDTO(i + 1, "Email required")); continue; }

                // check duplicates
                boolean exists = participantRepository.existsByEventAndEmail(event, email);
                if (exists) { errors.add(new RowErrorDTO(i + 1, "Duplicate email")); continue; }

                Participant p = Participant.builder()
                        .fullName(name)
                        .email(email)
                        .phone(phone)
                        .status("PENDING")
                        .certificateUuid(UUID.randomUUID().toString())
                        .event(event)
                        .build();

                participantsToSave.add(p);
            }

            participantRepository.saveAll(participantsToSave);

        } catch (Exception e) {
            throw new RuntimeException("Error processing file: " + e.getMessage());
        }

        return new UploadResultDTO(totalRows, participantsToSave.size(), errors.size(), errors);
    }

    private String getCellValue(Row row, Map<Integer, String> colMap, String columnName) {
        for (Map.Entry<Integer, String> e : colMap.entrySet()) {
            if (e.getValue().equalsIgnoreCase(columnName)) {
                Cell cell = row.getCell(e.getKey());
                if (cell == null) return "";
                cell.setCellType(CellType.STRING);
                return cell.getStringCellValue().trim();
            }
        }
        return "";
    }
    public List<Participant> getParticipantsByEvent(Long eventId) {
        return participantRepository.findByEventId(eventId);
    }
}

