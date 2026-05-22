package com.event.event_management.controller;

import com.event.event_management.dto.TicketRegistrationRequest;
import com.event.event_management.dto.TicketResponse;
import com.event.event_management.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService ticketService;

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(@Valid @RequestBody TicketRegistrationRequest request) {
         return new ResponseEntity<>(ticketService.register(request), HttpStatus.CREATED);
    }

    @PostMapping("/register")
    public ResponseEntity<TicketResponse> registerTicket(@Valid @RequestBody TicketRegistrationRequest request) {
        return new ResponseEntity<>(ticketService.register(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<TicketResponse>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicketById(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getTicketById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TicketResponse> updateTicket(@PathVariable Long id, @Valid @RequestBody TicketRegistrationRequest request) {
        return ResponseEntity.ok(ticketService.updateTicket(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable Long id) {
        ticketService.deleteTicket(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/attend")
    public ResponseEntity<TicketResponse> markAttendance(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.markAttendance(id));
    }
}