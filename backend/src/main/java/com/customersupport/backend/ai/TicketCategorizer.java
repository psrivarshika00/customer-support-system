package com.customersupport.backend.ai;

import com.customersupport.backend.ticket.TicketCategory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TicketCategorizer {

	private static final Logger log = LoggerFactory.getLogger(TicketCategorizer.class);

	private static final String SYSTEM_PROMPT = """
		You are a support-ticket triage assistant for a customer support system. \
		Classify the customer's email into exactly one of these categories:

		- BILLING: payments, invoices, charges, refunds, subscriptions, plan changes, pricing questions.
		- TECHNICAL: bugs, errors, crashes, broken features, product not working as expected, \
		integration or setup problems.
		- GENERAL: general questions about the product, account, or how something works, \
		that are not billing or technical issues.
		- OTHER: anything that does not clearly fit the above, or is unclear, spam-like, \
		or unrelated to product support.

		Respond with only the category.""";

	private final ChatClient chatClient;
	private final boolean apiKeyConfigured;

	public TicketCategorizer(ChatClient.Builder chatClientBuilder,
			@Value("${spring.ai.google.genai.api-key:}") String apiKey) {
		this.chatClient = chatClientBuilder.build();
		this.apiKeyConfigured = StringUtils.hasText(apiKey);
	}

	public TicketCategory categorize(String subject, String body) {
		if (!apiKeyConfigured) {
			log.warn("Skipping AI categorization: GEMINI_API_KEY is not configured; defaulting to GENERAL");
			return TicketCategory.GENERAL;
		}
		try {
			String userPrompt = "Subject: " + safe(subject) + "\n\nBody:\n" + safe(body);
			TicketCategory result = chatClient.prompt()
				.system(SYSTEM_PROMPT)
				.user(userPrompt)
				.call()
				.entity(TicketCategory.class);
			if (result == null) {
				log.warn("AI categorization returned null; defaulting to GENERAL. subject={}", subject);
				return TicketCategory.GENERAL;
			}
			return result;
		} catch (Exception ex) {
			log.warn("AI categorization failed; defaulting to GENERAL. subject={}", subject, ex);
			return TicketCategory.GENERAL;
		}
	}

	private static String safe(String value) {
		return value != null ? value : "";
	}

}
