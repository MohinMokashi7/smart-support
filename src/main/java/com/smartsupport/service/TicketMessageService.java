package com.smartsupport.service;

import com.smartsupport.dto.request.CreateTicketMessageRequest;
import com.smartsupport.dto.response.TicketMessageResponse;
import com.smartsupport.entity.Ticket;
import com.smartsupport.entity.TicketMessage;
import com.smartsupport.entity.User;
import com.smartsupport.repository.TicketMessageRepository;
import com.smartsupport.security.CurrentUserService;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@RequiredArgsConstructor
@Validated
@PreAuthorize("isAuthenticated()")
@Transactional(readOnly = true)
public class TicketMessageService {

    private final TicketMessageRepository messageRepository;
    private final TicketAccessService access;
    private final CurrentUserService currentUserService;

    @Transactional
    public TicketMessageResponse addMessage(Long ticketId,
                                            @NotNull @Valid CreateTicketMessageRequest request) {
        User sender = currentUserService.getCurrentUser();
        Ticket ticket = access.requireEditable(ticketId, sender);
        TicketMessage message = new TicketMessage();
        message.setTicket(ticket);
        message.setSender(sender);
        message.setMessage(request.message());
        return toResponse(messageRepository.save(message));
    }

    public List<TicketMessageResponse> getTicketMessages(Long ticketId) {
        access.requireReadable(ticketId, currentUserService.getCurrentUser());
        return messageRepository.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
                .map(this::toResponse)
                .toList();
    }

    private TicketMessageResponse toResponse(TicketMessage message) {
        return new TicketMessageResponse(message.getId(), message.getTicket().getId(),
                message.getSender().getId(), message.getMessage(), message.getCreatedAt());
    }
}
