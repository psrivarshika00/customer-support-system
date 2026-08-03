package com.customersupport.backend.ticket.dto;

import com.customersupport.backend.ticket.TicketCategory;

import jakarta.validation.constraints.NotBlank;

public record CreateTicketRequest(
	@NotBlank String customerEmail,
	@NotBlank String subject,
	TicketCategory category,
	@NotBlank String body
) {
}
