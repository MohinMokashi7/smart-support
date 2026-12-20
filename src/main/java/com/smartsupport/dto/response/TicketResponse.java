package com.smartsupport.dto.response;

import com.smartsupport.enums.TicketPriority;
import com.smartsupport.enums.TicketStatus;

import java.time.LocalDateTime;

public record TicketResponse(
        Long id,
        String title,
        String description,
        TicketStatus status,
        TicketPriority priority,
        Long createdById,
        Long assignedToId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
