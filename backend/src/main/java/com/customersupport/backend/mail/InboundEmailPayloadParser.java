package com.customersupport.backend.mail;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.customersupport.backend.mail.dto.InboundEmailPayload;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@Component
public class InboundEmailPayloadParser {

	private static final Logger log = LoggerFactory.getLogger(InboundEmailPayloadParser.class);
	private static final Pattern ANGLE_ADDRESS = Pattern.compile("<([^>]+)>");

	private final ReplyAddressResolver replyAddressResolver;
	private final ObjectMapper objectMapper = new ObjectMapper();

	public InboundEmailPayloadParser(ReplyAddressResolver replyAddressResolver) {
		this.replyAddressResolver = replyAddressResolver;
	}

	public InboundEmailPayload parse(MultipartHttpServletRequest request) {
		String toHeader = request.getParameter("to");
		String fromHeader = request.getParameter("from");
		String subject = StringUtils.hasText(request.getParameter("subject"))
			? request.getParameter("subject")
			: "(no subject)";
		String text = request.getParameter("text");
		String html = request.getParameter("html");
		String envelopeJson = request.getParameter("envelope");

		List<String> recipients = extractEnvelopeTo(envelopeJson);
		if (recipients.isEmpty()) {
			recipients = splitAddressList(toHeader);
		}

		Long ticketIdHint = recipients.stream()
			.map(replyAddressResolver::extractTicketId)
			.flatMap(Optional::stream)
			.findFirst()
			.orElse(null);

		String fromEmail = extractEmailAddress(fromHeader);
		String body = StringUtils.hasText(text)
			? text
			: StringUtils.hasText(html) ? Jsoup.parse(html).text() : "(empty message)";

		int attachmentCount = parseIntSafely(request.getParameter("attachments"));
		if (attachmentCount > 0) {
			log.warn("Inbound email has {} attachment(s); attachments are not supported yet and were discarded",
				attachmentCount);
		}

		return new InboundEmailPayload(ticketIdHint, fromEmail, subject, body);
	}

	private List<String> extractEnvelopeTo(String envelopeJson) {
		List<String> recipients = new ArrayList<>();
		if (!StringUtils.hasText(envelopeJson)) {
			return recipients;
		}
		try {
			JsonNode envelope = objectMapper.readTree(envelopeJson);
			JsonNode to = envelope.get("to");
			if (to != null && to.isArray()) {
				to.forEach(node -> recipients.add(node.asText()));
			}
		} catch (Exception ex) {
			log.warn("Failed to parse inbound email envelope JSON: {}", envelopeJson, ex);
		}
		return recipients;
	}

	private List<String> splitAddressList(String header) {
		if (!StringUtils.hasText(header)) {
			return List.of();
		}
		List<String> addresses = new ArrayList<>();
		for (String part : header.split(",")) {
			String address = extractEmailAddress(part);
			if (StringUtils.hasText(address)) {
				addresses.add(address);
			}
		}
		return addresses;
	}

	private String extractEmailAddress(String header) {
		if (header == null) {
			return null;
		}
		Matcher matcher = ANGLE_ADDRESS.matcher(header);
		return (matcher.find() ? matcher.group(1) : header).trim();
	}

	private int parseIntSafely(String value) {
		if (!StringUtils.hasText(value)) {
			return 0;
		}
		try {
			return Integer.parseInt(value.trim());
		} catch (NumberFormatException ex) {
			return 0;
		}
	}

}
