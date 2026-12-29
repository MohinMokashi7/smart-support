package com.smartsupport.service;

import com.smartsupport.dto.request.AssignTicketRequest;
import com.smartsupport.dto.request.CreateTicketRequest;
import com.smartsupport.dto.request.UpdateTicketPriorityRequest;
import com.smartsupport.dto.request.UpdateTicketRequest;
import com.smartsupport.dto.request.UpdateTicketStatusRequest;
import com.smartsupport.dto.response.TicketResponse;
import com.smartsupport.entity.Ticket;
import com.smartsupport.entity.User;
import com.smartsupport.enums.Role;
import com.smartsupport.enums.TicketPriority;
import com.smartsupport.enums.TicketStatus;
import com.smartsupport.exception.BusinessRuleException;
import com.smartsupport.exception.InvalidTicketStatusTransitionException;
import com.smartsupport.repository.TicketRepository;
import com.smartsupport.security.CurrentUserService;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@RequiredArgsConstructor
@Validated
@Transactional(readOnly = true)
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserService userService;
    private final TicketHistoryService historyService;
    private final TicketAccessService access;
    private final CurrentUserService currentUserService;

    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional
    public TicketResponse createTicket(@NotNull @Valid CreateTicketRequest request) {
        User creator = currentUserService.getCurrentUser();
        Ticket ticket = new Ticket();
        if (request.priority() != null && request.priority() != ticket.getPriority()) {
            throw new AccessDeniedException("Customers cannot set priority");
        }
        ticket.setCreatedBy(creator);
        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        return toResponse(ticketRepository.save(ticket));
    }

    @PreAuthorize("isAuthenticated()")
    public TicketResponse getTicketById(Long id) {
        return toResponse(access.requireReadable(id, currentUserService.getCurrentUser()));
    }

    @PreAuthorize("isAuthenticated()")
    public Page<TicketResponse> getTickets(Long creatorId, Long assignedAgentId, TicketStatus status,
                                           TicketPriority priority, Pageable pageable) {
        User actor = currentUserService.getCurrentUser();
        Long ownerId = actor.getRole() == Role.CUSTOMER ? actor.getId() : null;
        Long agentId = actor.getRole() == Role.AGENT ? actor.getId() : null;
        return ticketRepository.findVisibleTickets(ownerId, agentId, creatorId, assignedAgentId,
                status, priority, pageable).map(this::toResponse);
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @Transactional
    public TicketResponse updateTicket(Long id, @NotNull @Valid UpdateTicketRequest request) {
        Ticket ticket = access.requireEditable(id, currentUserService.getCurrentUser());
        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        return flushAndMap(ticket);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public TicketResponse assignTicket(Long id, @NotNull @Valid AssignTicketRequest request) {
        Ticket ticket = access.requireEditable(id, currentUserService.getCurrentUser());
        User agent = userService.requireUser(request.assignedToId());
        if (agent.getRole() != Role.AGENT) {
            throw new BusinessRuleException("Tickets can only be assigned to an agent");
        }
        ticket.setAssignedTo(agent);
        return flushAndMap(ticket);
    }

    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Transactional
    public TicketResponse updatePriority(Long id, @NotNull @Valid UpdateTicketPriorityRequest request) {
        Ticket ticket = access.requireEditable(id, currentUserService.getCurrentUser());
        ticket.setPriority(request.priority());
        return flushAndMap(ticket);
    }

    @PreAuthorize("isAuthenticated()")
    @Transactional
    public TicketResponse updateStatus(Long id, @NotNull @Valid UpdateTicketStatusRequest request) {
        User actor = currentUserService.getCurrentUser();
        Ticket ticket = access.lockForUpdate(id, actor);
        TicketStatus from = ticket.getStatus();
        TicketStatus to = request.status();
        if (actor.getRole() == Role.CUSTOMER && from != TicketStatus.RESOLVED) {
            throw new AccessDeniedException("Customers can only close or reopen resolved tickets");
        }
        if (actor.getRole() == Role.AGENT && to == TicketStatus.CLOSED) {
            throw new AccessDeniedException("Agents cannot close tickets");
        }

        boolean allowed = switch (from) {
            case OPEN -> to == TicketStatus.IN_PROGRESS;
            case IN_PROGRESS -> to == TicketStatus.RESOLVED;
            case RESOLVED -> to == TicketStatus.CLOSED || to == TicketStatus.IN_PROGRESS;
            case CLOSED -> false;
        };
        if (!allowed) {
            throw new InvalidTicketStatusTransitionException(from, to);
        }

        ticket.setStatus(to);
        historyService.recordTransition(ticket, actor, from);
        return flushAndMap(ticket);
    }

    private TicketResponse flushAndMap(Ticket ticket) {
        // Flush managed changes so Hibernate updates updatedAt before mapping.
        ticketRepository.flush();
        return toResponse(ticket);
    }

    private TicketResponse toResponse(Ticket ticket) {
        User agent = ticket.getAssignedTo();
        return new TicketResponse(ticket.getId(), ticket.getTitle(), ticket.getDescription(),
                ticket.getStatus(), ticket.getPriority(), ticket.getCreatedBy().getId(),
                agent == null ? null : agent.getId(), ticket.getCreatedAt(), ticket.getUpdatedAt());
    }
}
