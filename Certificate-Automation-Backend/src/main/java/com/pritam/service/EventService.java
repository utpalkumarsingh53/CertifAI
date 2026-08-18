package com.pritam.service;


import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pritam.dto.EventDTO;
import com.pritam.entity.Event;
import com.pritam.entity.Organizer;
import com.pritam.repository.EventRepository;
import com.pritam.repository.OrganizerRepository;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final OrganizerRepository organizerRepository;

    public Event addEvent(EventDTO dto,Organizer org) {
        Organizer organizer = org;

        Event event = Event.builder()
                .eventName(dto.getEventName())
                .description(dto.getDescription())
                .eventDate(dto.getEventDate())
                .organizer(organizer)
                .build();

        return eventRepository.save(event);
    }
    public List<Event> getEventsByOrganizer(Long organizerId) {
        return eventRepository.findByOrganizerId(organizerId);
    }
    public Event getEventById(Long eventId) {
    	return eventRepository.findById(eventId).get();
    }
    public List<Event> getAllEvents(){
    	return eventRepository.findAll();
    }
    
}

