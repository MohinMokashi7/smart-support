package com.smartsupport.repository;

import com.smartsupport.entity.Ticket;
import com.smartsupport.enums.TicketPriority;
import com.smartsupport.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("""
            select t from Ticket t
            where (:ownerId is null or t.createdBy.id = :ownerId)
              and (:agentId is null or t.assignedTo.id = :agentId)
              and (:creatorFilter is null or t.createdBy.id = :creatorFilter)
              and (:agentFilter is null or t.assignedTo.id = :agentFilter)
              and (:status is null or t.status = :status)
              and (:priority is null or t.priority = :priority)
            """)
    Page<Ticket> findVisibleTickets(Long ownerId, Long agentId, Long creatorFilter, Long agentFilter,
                                    TicketStatus status, TicketPriority priority, Pageable pageable);
}
