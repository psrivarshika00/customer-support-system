package com.customersupport.backend.ticket.dto;

import com.customersupport.backend.ticket.TicketStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
	@NotNull TicketStatus status
) {
}
