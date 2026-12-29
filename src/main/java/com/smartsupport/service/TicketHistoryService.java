package com.smartsupport.service;

import com.smartsupport.dto.response.TicketHistoryResponse;
import com.smartsupport.entity.Ticket;
import com.smartsupport.entity.TicketHistory;
import com.smartsupport.entity.User;
import com.smartsupport.enums.TicketStatus;
import com.smartsupport.repository.TicketHistoryRepository;
import com.smartsupport.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketHistoryService {

    private final TicketHistoryRepository historyRepository;
    private final TicketAccessService access;
    private final CurrentUserService currentUserService;

    @Transactional(propagation = Propagation.MANDATORY)
    void recordTransition(Ticket ticket, User actor, TicketStatus oldStatus) {
        TicketHistory history = new TicketHistory();
        history.setTicket(ticket);
        history.setChangedBy(actor);
        history.setOldStatus(oldStatus);
        history.setNewStatus(ticket.getStatus());
        historyRepository.save(history);
    }

    @PreAuthorize("isAuthenticated()")
    public List<TicketHistoryResponse> getTicketHistory(Long ticketId) {
        access.requireReadable(ticketId, currentUserService.getCurrentUser());
        return historyRepository.findByTicketIdOrderByChangedAtAsc(ticketId).stream()
                .map(this::toResponse)
                .toList();
    }

    private TicketHistoryResponse toResponse(TicketHistory history) {
        return new TicketHistoryResponse(history.getId(), history.getTicket().getId(),
                history.getChangedBy().getId(), history.getOldStatus(), history.getNewStatus(),
                history.getChangedAt());
    }
}
