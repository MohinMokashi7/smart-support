package com.smartsupport.service;

import com.smartsupport.dto.request.CreateTicketMessageRequest;
import com.smartsupport.dto.response.TicketMessageResponse;
import com.smartsupport.entity.Ticket;
import com.smartsupport.entity.TicketMessage;
import com.smartsupport.entity.User;
import com.smartsupport.exception.ResourceNotFoundException;
import com.smartsupport.repository.TicketMessageRepository;
import com.smartsupport.repository.TicketRepository;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@RequiredArgsConstructor
@Validated
@Transactional(readOnly = true)
public class TicketMessageService {

    private final TicketMessageRepository messageRepository;
    private final TicketRepository ticketRepository;
    private final TicketService ticketService;
    private final UserService userService;

    @Transactional
    public TicketMessageResponse addMessage(Long ticketId, @NotNull Long senderId,
                                            @NotNull @Valid CreateTicketMessageRequest request) {
        Ticket ticket = ticketService.requireEditableTicket(ticketId);
        User sender = userService.requireUser(senderId);
        TicketMessage message = new TicketMessage();
        message.setTicket(ticket);
        message.setSender(sender);
        message.setMessage(request.message());
        return toResponse(messageRepository.save(message));
    }

    public List<TicketMessageResponse> getTicketMessages(Long ticketId) {
        if (!ticketRepository.existsById(ticketId)) {
            throw new ResourceNotFoundException("Ticket not found: " + ticketId);
        }
        return messageRepository.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
                .map(this::toResponse)
                .toList();
    }

    private TicketMessageResponse toResponse(TicketMessage message) {
        return new TicketMessageResponse(message.getId(), message.getTicket().getId(),
                message.getSender().getId(), message.getMessage(), message.getCreatedAt());
    }
}
