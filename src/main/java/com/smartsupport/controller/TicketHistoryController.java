package com.smartsupport.controller;

import com.smartsupport.dto.response.TicketHistoryResponse;
import com.smartsupport.service.TicketHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tickets/{id}/history")
@RequiredArgsConstructor
public class TicketHistoryController {

    private final TicketHistoryService ticketHistoryService;

    @GetMapping
    public List<TicketHistoryResponse> getHistory(@PathVariable Long id) {
        return ticketHistoryService.getTicketHistory(id);
    }
}
