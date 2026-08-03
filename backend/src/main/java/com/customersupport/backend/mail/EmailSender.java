package com.customersupport.backend.mail;

public interface EmailSender {

	/**
	 * Sends a reply for the given ticket. Never throws; returns false on delivery failure
	 * so callers can surface it without losing the already-persisted reply.
	 */
	boolean sendReply(Long ticketId, String toEmail, String subject, String body);

}
