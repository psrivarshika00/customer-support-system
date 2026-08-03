package com.customersupport.backend.ticket.dto;

import java.time.Instant;
import java.util.List;

import com.customersupport.backend.ticket.Ticket;
import com.customersupport.backend.ticket.TicketCategory;
import com.customersupport.backend.ticket.TicketStatus;

public record TicketDetailResponse(
	Long id,
	String customerEmail,
	String subject,
	TicketStatus status,
	TicketCategory category,
	Instant createdAt,
	Instant updatedAt,
	List<TicketMessageResponse> messages
) {

	public static TicketDetailResponse from(Ticket ticket) {
		List<TicketMessageResponse> messages = ticket.getMessages().stream()
			.map(TicketMessageResponse::from)
			.toList();
		return new TicketDetailResponse(ticket.getId(), ticket.getCustomerEmail(), ticket.getSubject(),
			ticket.getStatus(), ticket.getCategory(), ticket.getCreatedAt(), ticket.getUpdatedAt(), messages);
	}

}
