package com.customersupport.backend.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.mail", name = "provider", havingValue = "smtp")
public class SmtpEmailSender implements EmailSender {

	private static final Logger log = LoggerFactory.getLogger(SmtpEmailSender.class);

	private final JavaMailSender mailSender;
	private final ReplyAddressResolver replyAddressResolver;

	public SmtpEmailSender(JavaMailSender mailSender, ReplyAddressResolver replyAddressResolver) {
		this.mailSender = mailSender;
		this.replyAddressResolver = replyAddressResolver;
	}

	@Override
	public boolean sendReply(Long ticketId, String toEmail, String subject, String body) {
		String fromAddress = replyAddressResolver.forTicket(ticketId);
		String subjectLine = subject != null && subject.regionMatches(true, 0, "Re:", 0, 3)
			? subject
			: "Re: " + subject;

		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(fromAddress);
		message.setReplyTo(fromAddress);
		message.setTo(toEmail);
		message.setSubject(subjectLine);
		message.setText(body);

		try {
			mailSender.send(message);
			return true;
		} catch (MailException ex) {
			log.error("SMTP send failed ticketId={}", ticketId, ex);
			return false;
		}
	}

}
