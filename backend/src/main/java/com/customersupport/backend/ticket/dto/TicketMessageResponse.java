package com.customersupport.backend.ticket.dto;

import java.time.Instant;

import com.customersupport.backend.ticket.MessageSender;
import com.customersupport.backend.ticket.TicketMessage;

public record TicketMessageResponse(
	Long id,
	MessageSender sender,
	String body,
	Instant createdAt,
	Boolean emailDelivered
) {

	public static TicketMessageResponse from(TicketMessage message) {
		return new TicketMessageResponse(message.getId(), message.getSender(), message.getBody(),
			message.getCreatedAt(), null);
	}

	public static TicketMessageResponse from(TicketMessage message, boolean emailDelivered) {
		return new TicketMessageResponse(message.getId(), message.getSender(), message.getBody(),
			message.getCreatedAt(), emailDelivered);
	}

}
