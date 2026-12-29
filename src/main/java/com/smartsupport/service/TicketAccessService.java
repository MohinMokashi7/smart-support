package com.smartsupport.service;

import com.smartsupport.entity.Ticket;
import com.smartsupport.entity.User;
import com.smartsupport.enums.TicketStatus;
import com.smartsupport.exception.BusinessRuleException;
import com.smartsupport.exception.ResourceNotFoundException;
import com.smartsupport.repository.TicketRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
class TicketAccessService {

    private final TicketRepository ticketRepository;
    private final EntityManager entityManager;

    Ticket requireReadable(Long id, User actor) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found: " + id));
        checkAccess(ticket, actor);
        return ticket;
    }

    Ticket lockForUpdate(Long id, User actor) {
        // Check the assignment after acquiring the same lock used for reassignment.
        Ticket ticket = entityManager.find(Ticket.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (ticket == null) {
            throw new ResourceNotFoundException("Ticket not found: " + id);
        }
        checkAccess(ticket, actor);
        return ticket;
    }

    Ticket requireEditable(Long id, User actor) {
        Ticket ticket = lockForUpdate(id, actor);
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new BusinessRuleException("Closed tickets cannot be modified");
        }
        return ticket;
    }

    private void checkAccess(Ticket ticket, User actor) {
        boolean allowed = switch (actor.getRole()) {
            case ADMIN -> true;
            case CUSTOMER -> actor.getId().equals(ticket.getCreatedBy().getId());
            case AGENT -> ticket.getAssignedTo() != null
                    && actor.getId().equals(ticket.getAssignedTo().getId());
        };
        if (!allowed) {
            throw new AccessDeniedException("Ticket access denied");
        }
    }
}
