package com.customersupport.backend.ticket;

import java.util.List;

import com.customersupport.backend.ticket.dto.CategoryCountResponse;
import com.customersupport.backend.ticket.dto.StatusCountResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

	Page<Ticket> findByStatusAndCategory(TicketStatus status, TicketCategory category, Pageable pageable);

	Page<Ticket> findByStatus(TicketStatus status, Pageable pageable);

	Page<Ticket> findByCategory(TicketCategory category, Pageable pageable);

	List<Ticket> findByCustomerEmailIgnoreCaseAndStatusNotOrderByUpdatedAtDesc(String customerEmail,
		TicketStatus excludedStatus);

	@Query("select new com.customersupport.backend.ticket.dto.StatusCountResponse(t.status, count(t)) "
		+ "from Ticket t group by t.status")
	List<StatusCountResponse> countGroupedByStatus();

	@Query("select new com.customersupport.backend.ticket.dto.CategoryCountResponse(t.category, count(t)) "
		+ "from Ticket t group by t.category")
	List<CategoryCountResponse> countGroupedByCategory();

}
