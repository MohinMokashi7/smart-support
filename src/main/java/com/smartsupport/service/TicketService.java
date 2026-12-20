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
import com.smartsupport.exception.ResourceNotFoundException;
import com.smartsupport.repository.TicketRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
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
    private final EntityManager entityManager;

    @Transactional
    public TicketResponse createTicket(@NotNull Long createdById, @NotNull @Valid CreateTicketRequest request) {
        User creator = userService.requireUser(createdById);
        if (creator.getRole() != Role.CUSTOMER) {
            throw new BusinessRuleException("Only a customer can create a ticket");
        }

        Ticket ticket = new Ticket();
        ticket.setCreatedBy(creator);
        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        if (request.priority() != null) {
            ticket.setPriority(request.priority());
        }
        return toResponse(ticketRepository.save(ticket));
    }

    public TicketResponse getTicketById(Long id) {
        return ticketRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found: " + id));
    }

    public Page<TicketResponse> getAllTickets(Pageable pageable) {
        return ticketRepository.findAll(pageable).map(this::toResponse);
    }

    public Page<TicketResponse> getTicketsByCreator(Long creatorId, Pageable pageable) {
        return ticketRepository.findByCreatedById(creatorId, pageable).map(this::toResponse);
    }

    public Page<TicketResponse> getTicketsByAssignedAgent(Long agentId, Pageable pageable) {
        return ticketRepository.findByAssignedToId(agentId, pageable).map(this::toResponse);
    }

    public Page<TicketResponse> getTicketsByStatus(TicketStatus status, Pageable pageable) {
        return ticketRepository.findByStatus(status, pageable).map(this::toResponse);
    }

    public Page<TicketResponse> getTicketsByPriority(TicketPriority priority, Pageable pageable) {
        return ticketRepository.findByPriority(priority, pageable).map(this::toResponse);
    }

    @Transactional
    public TicketResponse updateTicket(Long id, @NotNull @Valid UpdateTicketRequest request) {
        Ticket ticket = requireEditableTicket(id);
        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        return flushAndMap(ticket);
    }

    @Transactional
    public TicketResponse assignTicket(Long id, @NotNull @Valid AssignTicketRequest request) {
        Ticket ticket = requireEditableTicket(id);
        User agent = userService.requireUser(request.assignedToId());
        if (agent.getRole() != Role.AGENT) {
            throw new BusinessRuleException("Tickets can only be assigned to an agent");
        }
        ticket.setAssignedTo(agent);
        return flushAndMap(ticket);
    }

    @Transactional
    public TicketResponse updatePriority(Long id, @NotNull @Valid UpdateTicketPriorityRequest request) {
        Ticket ticket = requireEditableTicket(id);
        ticket.setPriority(request.priority());
        return flushAndMap(ticket);
    }

    @Transactional
    public TicketResponse updateStatus(Long id, @NotNull Long changedById,
                                       @NotNull @Valid UpdateTicketStatusRequest request) {
        Ticket ticket = lockTicket(id);
        TicketStatus from = ticket.getStatus();
        TicketStatus to = request.status();
        boolean allowed = switch (from) {
            case OPEN -> to == TicketStatus.IN_PROGRESS;
            case IN_PROGRESS -> to == TicketStatus.RESOLVED;
            case RESOLVED -> to == TicketStatus.CLOSED || to == TicketStatus.IN_PROGRESS;
            case CLOSED -> false;
        };
        if (!allowed) {
            throw new InvalidTicketStatusTransitionException(from, to);
        }

        User actor = userService.requireUser(changedById);
        ticket.setStatus(to);
        historyService.recordTransition(ticket, actor, from);
        return flushAndMap(ticket);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    Ticket requireEditableTicket(Long id) {
        Ticket ticket = lockTicket(id);
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new BusinessRuleException("Closed tickets cannot be modified");
        }
        return ticket;
    }

    private Ticket lockTicket(Long id) {
        // Serialize edits and message creation with closing the ticket.
        Ticket ticket = entityManager.find(Ticket.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (ticket == null) {
            throw new ResourceNotFoundException("Ticket not found: " + id);
        }
        return ticket;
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
