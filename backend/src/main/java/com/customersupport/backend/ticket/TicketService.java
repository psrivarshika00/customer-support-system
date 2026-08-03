package com.customersupport.backend.ticket;

import java.util.Arrays;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.customersupport.backend.ai.AutoResponseResult;
import com.customersupport.backend.ai.KnowledgeBaseAutoResponder;
import com.customersupport.backend.ai.TicketCategorizer;
import com.customersupport.backend.mail.EmailSender;
import com.customersupport.backend.ticket.dto.CategoryCountResponse;
import com.customersupport.backend.ticket.dto.StatusCountResponse;
import com.customersupport.backend.ticket.dto.TicketStatsResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class TicketService {

	private static final Logger log = LoggerFactory.getLogger(TicketService.class);
	private static final Pattern REPLY_PREFIX = Pattern.compile("(?i)^(re|fwd?)\\s*:\\s*");

	private final TicketRepository ticketRepository;
	private final TicketMessageRepository ticketMessageRepository;
	private final EmailSender emailSender;
	private final TicketCategorizer ticketCategorizer;
	private final KnowledgeBaseAutoResponder autoResponder;

	public TicketService(TicketRepository ticketRepository, TicketMessageRepository ticketMessageRepository,
			EmailSender emailSender, TicketCategorizer ticketCategorizer, KnowledgeBaseAutoResponder autoResponder) {
		this.ticketRepository = ticketRepository;
		this.ticketMessageRepository = ticketMessageRepository;
		this.emailSender = emailSender;
		this.ticketCategorizer = ticketCategorizer;
		this.autoResponder = autoResponder;
	}

	public Ticket createTicket(String customerEmail, String subject, TicketCategory category, String firstMessageBody) {
		Ticket ticket = new Ticket();
		ticket.setCustomerEmail(customerEmail);
		ticket.setSubject(subject);
		ticket.setStatus(TicketStatus.NEW);
		ticket.setCategory(category != null ? category : ticketCategorizer.categorize(subject, firstMessageBody));

		TicketMessage firstMessage = new TicketMessage();
		firstMessage.setTicket(ticket);
		firstMessage.setSender(MessageSender.CUSTOMER);
		firstMessage.setBody(firstMessageBody);
		ticket.getMessages().add(firstMessage);

		Ticket saved = ticketRepository.save(ticket);
		applyAutoResponse(saved, subject, firstMessageBody);
		return saved;
	}

	private void applyAutoResponse(Ticket ticket, String subject, String body) {
		AutoResponseResult result = autoResponder.attemptAutoResponse(subject, body);

		if (result.answered()) {
			TicketMessage message = new TicketMessage();
			message.setTicket(ticket);
			message.setSender(MessageSender.AI);
			message.setBody(result.replyBody());
			ticketMessageRepository.save(message);

			boolean delivered = emailSender.sendReply(ticket.getId(), ticket.getCustomerEmail(), ticket.getSubject(),
				result.replyBody());
			if (!delivered) {
				log.warn("AI auto-response email failed to send for ticket {}", ticket.getId());
			}

			ticket.setStatus(TicketStatus.AUTO_RESOLVED);
		} else {
			ticket.setStatus(TicketStatus.ESCALATED);
		}

		ticketRepository.save(ticket);
	}

	@Transactional(readOnly = true)
	public Page<Ticket> listTickets(TicketStatus status, TicketCategory category, Pageable pageable) {
		if (status != null && category != null) {
			return ticketRepository.findByStatusAndCategory(status, category, pageable);
		}
		if (status != null) {
			return ticketRepository.findByStatus(status, pageable);
		}
		if (category != null) {
			return ticketRepository.findByCategory(category, pageable);
		}
		return ticketRepository.findAll(pageable);
	}

	@Transactional(readOnly = true)
	public Ticket getTicketOrThrow(Long id) {
		return ticketRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found: " + id));
	}

	public Ticket updateStatus(Long id, TicketStatus newStatus) {
		Ticket ticket = getTicketOrThrow(id);
		ticket.setStatus(newStatus);
		return ticketRepository.save(ticket);
	}

	public Ticket updateCategory(Long id, TicketCategory newCategory) {
		Ticket ticket = getTicketOrThrow(id);
		ticket.setCategory(newCategory);
		return ticketRepository.save(ticket);
	}

	@Transactional(readOnly = true)
	public TicketStatsResponse getStats() {
		Map<TicketStatus, Long> statusCounts = ticketRepository.countGroupedByStatus().stream()
			.collect(Collectors.toMap(StatusCountResponse::status, StatusCountResponse::count));
		var byStatus = Arrays.stream(TicketStatus.values())
			.map(status -> new StatusCountResponse(status, statusCounts.getOrDefault(status, 0L)))
			.toList();

		Map<TicketCategory, Long> categoryCounts = ticketRepository.countGroupedByCategory().stream()
			.collect(Collectors.toMap(CategoryCountResponse::category, CategoryCountResponse::count));
		var byCategory = Arrays.stream(TicketCategory.values())
			.map(category -> new CategoryCountResponse(category, categoryCounts.getOrDefault(category, 0L)))
			.toList();

		return new TicketStatsResponse(ticketRepository.count(), byStatus, byCategory);
	}

	public AdminReplyResult addAdminReply(Long id, String body) {
		Ticket ticket = getTicketOrThrow(id);

		TicketMessage message = new TicketMessage();
		message.setTicket(ticket);
		message.setSender(MessageSender.ADMIN);
		message.setBody(body);
		TicketMessage saved = ticketMessageRepository.save(message);

		boolean delivered = emailSender.sendReply(ticket.getId(), ticket.getCustomerEmail(), ticket.getSubject(), body);

		return new AdminReplyResult(saved, delivered);
	}

	public Ticket ingestInboundEmail(Long ticketIdHint, String fromEmail, String subject, String body) {
		Ticket ticket = ticketIdHint != null ? ticketRepository.findById(ticketIdHint).orElse(null) : null;

		if (ticket != null && (fromEmail == null || !fromEmail.equalsIgnoreCase(ticket.getCustomerEmail()))) {
			log.warn("Rejected inbound email for ticket {}: sender {} does not match customerEmail {}",
				ticket.getId(), fromEmail, ticket.getCustomerEmail());
			return ticket;
		}

		if (ticket == null && fromEmail != null) {
			String normalizedIncomingSubject = normalizeSubject(subject);
			ticket = ticketRepository
				.findByCustomerEmailIgnoreCaseAndStatusNotOrderByUpdatedAtDesc(fromEmail, TicketStatus.CLOSED)
				.stream()
				.filter(candidate -> normalizeSubject(candidate.getSubject()).equalsIgnoreCase(normalizedIncomingSubject))
				.findFirst()
				.orElse(null);
		}

		if (ticket == null) {
			return createTicket(fromEmail, subject, null, body);
		}

		if (ticket.getStatus() == TicketStatus.RESOLVED || ticket.getStatus() == TicketStatus.CLOSED) {
			ticket.setStatus(TicketStatus.REOPENED);
		}

		// Follow-up messages on an already-tracked ticket don't attempt auto-response -
		// only first-contact tickets do (see createTicket/applyAutoResponse). An admin
		// or a prior AI resolution is already involved with this thread, so replying
		// again here risks talking over them.
		TicketMessage message = new TicketMessage();
		message.setTicket(ticket);
		message.setSender(MessageSender.CUSTOMER);
		message.setBody(body);
		ticketMessageRepository.save(message);

		return ticketRepository.save(ticket);
	}

	/**
	 * Strips leading "Re:"/"Fwd:"/"Fw:" reply/forward prefixes (repeated, case-insensitive)
	 * so a follow-up email's subject can be compared against the ticket's original subject -
	 * mail clients prepend these on reply, so a literal match would never link a thread.
	 */
	private static String normalizeSubject(String subject) {
		if (subject == null) {
			return "";
		}
		String normalized = subject.trim();
		Matcher matcher = REPLY_PREFIX.matcher(normalized);
		while (matcher.find()) {
			normalized = normalized.substring(matcher.end()).trim();
			matcher = REPLY_PREFIX.matcher(normalized);
		}
		return normalized;
	}

}
