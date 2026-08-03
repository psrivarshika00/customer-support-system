package com.customersupport.backend.ticket.dto;

import com.customersupport.backend.ticket.TicketStatus;

public record StatusCountResponse(
	TicketStatus status,
	long count
) {
}
