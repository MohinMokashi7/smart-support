package com.smartsupport.controller;

import com.smartsupport.dto.request.CreateTicketMessageRequest;
import com.smartsupport.dto.response.TicketMessageResponse;
import com.smartsupport.service.TicketMessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tickets/{id}/messages")
@RequiredArgsConstructor
public class TicketMessageController {

    private final TicketMessageService ticketMessageService;

    @PostMapping
    public ResponseEntity<TicketMessageResponse> addMessage(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long senderId,
            @Valid @RequestBody CreateTicketMessageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ticketMessageService.addMessage(id, senderId, request));
    }

    @GetMapping
    public List<TicketMessageResponse> getMessages(@PathVariable Long id) {
        return ticketMessageService.getTicketMessages(id);
    }
}
