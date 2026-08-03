package com.customersupport.backend.mail;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ReplyAddressResolver {

	private final String localPart;
	private final String domain;
	private final Pattern ticketIdPattern;

	public ReplyAddressResolver(@Value("${app.mail.support-address}") String supportAddress) {
		int at = supportAddress.indexOf('@');
		this.localPart = supportAddress.substring(0, at);
		this.domain = supportAddress.substring(at + 1);
		this.ticketIdPattern = Pattern.compile(
			"^" + Pattern.quote(localPart) + "\\+(\\d+)@" + Pattern.quote(domain) + "$",
			Pattern.CASE_INSENSITIVE);
	}

	public String forTicket(Long ticketId) {
		return localPart + "+" + ticketId + "@" + domain;
	}

	public Optional<Long> extractTicketId(String candidateAddress) {
		if (candidateAddress == null) {
			return Optional.empty();
		}
		Matcher matcher = ticketIdPattern.matcher(candidateAddress.trim());
		return matcher.matches() ? Optional.of(Long.parseLong(matcher.group(1))) : Optional.empty();
	}

}
