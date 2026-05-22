package com.event.event_management.dto;

import lombok.Data;

@Data
public class TicketResponse {
    private Long id;
    private Long eventId;
    private Long userId;
    private String eventTitle;
    private String userName;
    private boolean attended;
}