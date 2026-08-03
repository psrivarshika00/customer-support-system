package com.customersupport.backend.ticket.dto;

import com.customersupport.backend.ticket.TicketCategory;

import jakarta.validation.constraints.NotNull;

public record UpdateCategoryRequest(
	@NotNull TicketCategory category
) {
}
