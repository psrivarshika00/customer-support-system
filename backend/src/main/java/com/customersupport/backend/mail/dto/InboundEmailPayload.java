package com.customersupport.backend.mail.dto;

public record InboundEmailPayload(Long ticketIdHint, String fromEmail, String subject, String body) {

}
