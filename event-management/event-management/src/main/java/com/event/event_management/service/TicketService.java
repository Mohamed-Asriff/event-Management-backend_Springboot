package com.event.event_management.service;

import com.event.event_management.dto.TicketRegistrationRequest;
import com.event.event_management.dto.TicketResponse;
import com.event.event_management.entity.Event;
import com.event.event_management.entity.Ticket;
import com.event.event_management.entity.User;
import com.event.event_management.exception.ResourceNotFoundException;
import com.event.event_management.exception.TicketLimitExceededException;
import com.event.event_management.repository.EventRepository;
import com.event.event_management.repository.TicketRepository;
import com.event.event_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    @Transactional
    public TicketResponse register(TicketRegistrationRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        if (event.getAvailableTickets() <= 0) {
            throw new TicketLimitExceededException("No tickets available for this event");
        }

        event.setAvailableTickets(event.getAvailableTickets() - 1);
        eventRepository.save(event);

        Ticket ticket = Ticket.builder()
                .user(user)
                .event(event)
                .attended(false)
                .build();
        
        return mapToResponse(ticketRepository.save(ticket));
    }

    public List<TicketResponse> getAllTickets() {
        return ticketRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public TicketResponse getTicketById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
        return mapToResponse(ticket);
    }

    public TicketResponse updateTicket(Long id, TicketRegistrationRequest request) {
        // Simple update logic for demonstration
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        ticket.setUser(user);
        ticket.setEvent(event);

        return mapToResponse(ticketRepository.save(ticket));
    }

    public void deleteTicket(Long id) {
        if (!ticketRepository.existsById(id)) {
            throw new ResourceNotFoundException("Ticket not found with id: " + id);
        }
        ticketRepository.deleteById(id);
    }

    public TicketResponse markAttendance(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        
        ticket.setAttended(true);
        return mapToResponse(ticketRepository.save(ticket));
    }

    private TicketResponse mapToResponse(Ticket ticket) {
        TicketResponse response = new TicketResponse();
        response.setId(ticket.getId());
        response.setEventId(ticket.getEvent().getId());
        response.setUserId(ticket.getUser().getId());
        response.setEventTitle(ticket.getEvent().getTitle());
        response.setUserName(ticket.getUser().getName());
        response.setAttended(ticket.getAttended());
        return response;
    }
}