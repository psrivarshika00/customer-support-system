package com.customersupport.backend.mail;

import java.io.IOException;

import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.mail", name = "provider", havingValue = "sendgrid")
public class SendGridEmailSender implements EmailSender {

	private static final Logger log = LoggerFactory.getLogger(SendGridEmailSender.class);

	private final SendGrid sendGridClient;
	private final ReplyAddressResolver replyAddressResolver;

	public SendGridEmailSender(SendGrid sendGridClient, ReplyAddressResolver replyAddressResolver) {
		this.sendGridClient = sendGridClient;
		this.replyAddressResolver = replyAddressResolver;
	}

	@Override
	public boolean sendReply(Long ticketId, String toEmail, String subject, String body) {
		String fromAddress = replyAddressResolver.forTicket(ticketId);
		Email from = new Email(fromAddress, "Support");
		Email to = new Email(toEmail);
		String subjectLine = subject != null && subject.regionMatches(true, 0, "Re:", 0, 3)
			? subject
			: "Re: " + subject;

		Mail mail = new Mail(from, subjectLine, to, new Content("text/plain", body));
		mail.setReplyTo(from);

		Request request = new Request();
		try {
			request.setMethod(Method.POST);
			request.setEndpoint("mail/send");
			request.setBody(mail.build());
			Response response = sendGridClient.api(request);
			if (response.getStatusCode() >= 200 && response.getStatusCode() < 300) {
				return true;
			}
			log.error("SendGrid send failed ticketId={} status={} body={}", ticketId, response.getStatusCode(),
				response.getBody());
			return false;
		} catch (IOException ex) {
			log.error("SendGrid send threw exception ticketId={}", ticketId, ex);
			return false;
		}
	}

}
