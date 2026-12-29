package com.smartsupport.controller;

import com.smartsupport.dto.request.AssignTicketRequest;
import com.smartsupport.dto.request.CreateTicketRequest;
import com.smartsupport.dto.request.UpdateTicketPriorityRequest;
import com.smartsupport.dto.request.UpdateTicketRequest;
import com.smartsupport.dto.request.UpdateTicketStatusRequest;
import com.smartsupport.dto.response.TicketResponse;
import com.smartsupport.enums.TicketPriority;
import com.smartsupport.enums.TicketStatus;
import com.smartsupport.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody CreateTicketRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.createTicket(request));
    }

    @GetMapping
    public Page<TicketResponse> getTickets(
            @RequestParam(required = false) Long creatorId,
            @RequestParam(required = false) Long assignedAgentId,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            Pageable pageable) {
        long filters = Stream.of(creatorId, assignedAgentId, status, priority)
                .filter(Objects::nonNull)
                .count();
        if (filters > 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use only one ticket filter at a time");
        }

        return ticketService.getTickets(creatorId, assignedAgentId, status, priority, pageable);
    }

    @GetMapping("/{id}")
    public TicketResponse getTicket(@PathVariable Long id) {
        return ticketService.getTicketById(id);
    }

    @PutMapping("/{id}")
    public TicketResponse updateTicket(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketRequest request) {
        return ticketService.updateTicket(id, request);
    }

    @PatchMapping("/{id}/assign")
    public TicketResponse assignTicket(
            @PathVariable Long id,
            @Valid @RequestBody AssignTicketRequest request) {
        return ticketService.assignTicket(id, request);
    }

    @PatchMapping("/{id}/status")
    public TicketResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketStatusRequest request) {
        return ticketService.updateStatus(id, request);
    }

    @PatchMapping("/{id}/priority")
    public TicketResponse updatePriority(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketPriorityRequest request) {
        return ticketService.updatePriority(id, request);
    }
}
