package com.customersupport.backend.ticket.dto;

import jakarta.validation.constraints.NotBlank;

public record ReplyRequest(
	@NotBlank String body
) {
}
