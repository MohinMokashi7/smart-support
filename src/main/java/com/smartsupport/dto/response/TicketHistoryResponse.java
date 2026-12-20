package com.smartsupport.dto.response;

import com.smartsupport.enums.TicketStatus;

import java.time.LocalDateTime;

public record TicketHistoryResponse(
        Long id,
        Long ticketId,
        Long changedById,
        TicketStatus oldStatus,
        TicketStatus newStatus,
        LocalDateTime changedAt
) {
}
