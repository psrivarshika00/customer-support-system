package com.customersupport.backend.mail;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import com.customersupport.backend.mail.dto.InboundEmailPayload;
import com.customersupport.backend.ticket.TicketService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequestMapping("/api/webhooks/inbound-email")
public class InboundEmailController {

	private static final Logger log = LoggerFactory.getLogger(InboundEmailController.class);

	private final TicketService ticketService;
	private final InboundEmailPayloadParser payloadParser;
	private final String expectedToken;

	public InboundEmailController(TicketService ticketService, InboundEmailPayloadParser payloadParser,
			@Value("${app.mail.inbound.webhook-token}") String expectedToken) {
		this.ticketService = ticketService;
		this.payloadParser = payloadParser;
		this.expectedToken = expectedToken;
	}

	@PostMapping(path = "/{token}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Void> receive(@PathVariable String token, MultipartHttpServletRequest request) {
		if (!isValidToken(token)) {
			log.warn("Rejected inbound email webhook call with invalid token");
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		try {
			InboundEmailPayload payload = payloadParser.parse(request);
			ticketService.ingestInboundEmail(payload.ticketIdHint(), payload.fromEmail(), payload.subject(),
				payload.body());
		} catch (Exception ex) {
			log.error("Failed to process inbound email webhook payload", ex);
		}
		return ResponseEntity.ok().build();
	}

	private boolean isValidToken(String token) {
		if (expectedToken == null || expectedToken.isBlank() || token == null) {
			return false;
		}
		byte[] expectedBytes = expectedToken.getBytes(StandardCharsets.UTF_8);
		byte[] actualBytes = token.getBytes(StandardCharsets.UTF_8);
		return MessageDigest.isEqual(expectedBytes, actualBytes);
	}

}
