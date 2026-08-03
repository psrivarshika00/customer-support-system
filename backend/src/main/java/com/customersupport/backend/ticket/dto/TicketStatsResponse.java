package com.customersupport.backend.ticket.dto;

import java.util.List;

public record TicketStatsResponse(
	long totalTickets,
	List<StatusCountResponse> byStatus,
	List<CategoryCountResponse> byCategory
) {
}
