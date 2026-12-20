package com.smartsupport.dto.request;

import com.smartsupport.enums.TicketPriority;
import jakarta.validation.constraints.NotNull;

public record UpdateTicketPriorityRequest(
        @NotNull TicketPriority priority
) {
}
