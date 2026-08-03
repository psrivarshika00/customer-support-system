package com.customersupport.backend.ticket;

import com.customersupport.backend.ticket.dto.CreateTicketRequest;
import com.customersupport.backend.ticket.dto.ReplyRequest;
import com.customersupport.backend.ticket.dto.TicketDetailResponse;
import com.customersupport.backend.ticket.dto.TicketMessageResponse;
import com.customersupport.backend.ticket.dto.TicketStatsResponse;
import com.customersupport.backend.ticket.dto.TicketSummaryResponse;
import com.customersupport.backend.ticket.dto.UpdateCategoryRequest;
import com.customersupport.backend.ticket.dto.UpdateStatusRequest;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

	private final TicketService ticketService;

	public TicketController(TicketService ticketService) {
		this.ticketService = ticketService;
	}

	@PostMapping
	public ResponseEntity<TicketDetailResponse> create(@RequestBody @Valid CreateTicketRequest request) {
		Ticket ticket = ticketService.createTicket(request.customerEmail(), request.subject(), request.category(),
			request.body());
		return ResponseEntity.status(HttpStatus.CREATED).body(TicketDetailResponse.from(ticket));
	}

	@GetMapping
	public ResponseEntity<Page<TicketSummaryResponse>> list(
			@RequestParam(required = false) TicketStatus status,
			@RequestParam(required = false) TicketCategory category,
			@PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
		Page<TicketSummaryResponse> page = ticketService.listTickets(status, category, pageable)
			.map(TicketSummaryResponse::from);
		return ResponseEntity.ok(page);
	}

	@GetMapping("/stats")
	public ResponseEntity<TicketStatsResponse> stats() {
		return ResponseEntity.ok(ticketService.getStats());
	}

	@GetMapping("/{id}")
	public ResponseEntity<TicketDetailResponse> get(@PathVariable Long id) {
		Ticket ticket = ticketService.getTicketOrThrow(id);
		return ResponseEntity.ok(TicketDetailResponse.from(ticket));
	}

	@PatchMapping("/{id}/status")
	public ResponseEntity<TicketDetailResponse> updateStatus(@PathVariable Long id,
			@RequestBody @Valid UpdateStatusRequest request) {
		Ticket ticket = ticketService.updateStatus(id, request.status());
		return ResponseEntity.ok(TicketDetailResponse.from(ticket));
	}

	@PatchMapping("/{id}/category")
	public ResponseEntity<TicketDetailResponse> updateCategory(@PathVariable Long id,
			@RequestBody @Valid UpdateCategoryRequest request) {
		Ticket ticket = ticketService.updateCategory(id, request.category());
		return ResponseEntity.ok(TicketDetailResponse.from(ticket));
	}

	@PostMapping("/{id}/messages")
	public ResponseEntity<TicketMessageResponse> reply(@PathVariable Long id,
			@RequestBody @Valid ReplyRequest request) {
		AdminReplyResult result = ticketService.addAdminReply(id, request.body());
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(TicketMessageResponse.from(result.message(), result.emailDelivered()));
	}

}
