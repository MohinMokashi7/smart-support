package com.smartsupport.exception;

import com.smartsupport.enums.TicketStatus;

public class InvalidTicketStatusTransitionException extends BusinessRuleException {

    public InvalidTicketStatusTransitionException(TicketStatus from, TicketStatus to) {
        super("Invalid ticket status transition from " + from + " to " + to);
    }
}
