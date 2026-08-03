package com.customersupport.backend.ticket.dto;

import java.time.Instant;

import com.customersupport.backend.ticket.Ticket;
import com.customersupport.backend.ticket.TicketCategory;
import com.customersupport.backend.ticket.TicketStatus;

public record TicketSummaryResponse(
	Long id,
	String customerEmail,
	String subject,
	TicketStatus status,
	TicketCategory category,
	Instant createdAt,
	Instant updatedAt
) {

	public static TicketSummaryResponse from(Ticket ticket) {
		return new TicketSummaryResponse(ticket.getId(), ticket.getCustomerEmail(), ticket.getSubject(),
			ticket.getStatus(), ticket.getCategory(), ticket.getCreatedAt(), ticket.getUpdatedAt());
	}

}
