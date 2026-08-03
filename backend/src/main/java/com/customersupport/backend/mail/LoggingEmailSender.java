package com.customersupport.backend.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.mail", name = "provider", havingValue = "logging", matchIfMissing = true)
public class LoggingEmailSender implements EmailSender {

	private static final Logger log = LoggerFactory.getLogger(LoggingEmailSender.class);

	@Override
	public boolean sendReply(Long ticketId, String toEmail, String subject, String body) {
		log.info("Stub email send - ticketId={} to={} subject={} body={}", ticketId, toEmail, subject, body);
		return true;
	}

}
