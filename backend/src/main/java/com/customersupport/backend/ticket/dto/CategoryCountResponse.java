package com.customersupport.backend.ticket.dto;

import com.customersupport.backend.ticket.TicketCategory;

public record CategoryCountResponse(
	TicketCategory category,
	long count
) {
}
