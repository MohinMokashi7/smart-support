package com.smartsupport.dto.response;


import java.time.LocalDateTime;

public record TicketMessageResponse(
        Long id,
        Long ticketId,
        Long senderId,
        String message,
        LocalDateTime createdAt
) {
}
