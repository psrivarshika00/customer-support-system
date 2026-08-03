package com.customersupport.backend.ai;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class KnowledgeBaseAutoResponder {

	private static final Logger log = LoggerFactory.getLogger(KnowledgeBaseAutoResponder.class);

	private static final String SYSTEM_PROMPT_TEMPLATE = """
		You are a customer support assistant. Answer the customer's question using ONLY \
		the knowledge base context provided below. Do not use any outside knowledge, do \
		not guess, and do not make up policy details that are not present in the context.

		If the context does not clearly and completely answer the customer's question, \
		set canAnswer to false and leave answer empty - do not attempt a partial or \
		best-guess answer.

		If you can answer, write the answer text directly to the customer (no meta \
		commentary, no mention of "the knowledge base" or "the context"), and set \
		canAnswer to true.

		Knowledge base context:
		%s""";

	private final ChatClient chatClient;
	private final VectorStore vectorStore;
	private final boolean apiKeyConfigured;
	private final boolean enabled;
	private final int topK;

	public KnowledgeBaseAutoResponder(ChatClient.Builder chatClientBuilder, VectorStore vectorStore,
			@Value("${spring.ai.google.genai.api-key:}") String apiKey,
			@Value("${app.ai.auto-response.enabled:true}") boolean enabled,
			@Value("${app.ai.auto-response.top-k:3}") int topK) {
		this.chatClient = chatClientBuilder.build();
		this.vectorStore = vectorStore;
		this.apiKeyConfigured = StringUtils.hasText(apiKey);
		this.enabled = enabled;
		this.topK = topK;
	}

	public AutoResponseResult attemptAutoResponse(String subject, String body) {
		if (!enabled) {
			log.info("Skipping AI auto-response: disabled via app.ai.auto-response.enabled");
			return AutoResponseResult.notAnswered();
		}
		if (!apiKeyConfigured) {
			log.warn("Skipping AI auto-response: GEMINI_API_KEY is not configured");
			return AutoResponseResult.notAnswered();
		}

		try {
			String query = safe(subject) + "\n\n" + safe(body);

			List<Document> matches = vectorStore.similaritySearch(
				SearchRequest.builder().query(query).topK(topK).build());

			if (matches.isEmpty()) {
				log.info("No knowledge base sections matched; escalating to admin");
				return AutoResponseResult.notAnswered();
			}

			String context = matches.stream()
				.map(Document::getText)
				.reduce((a, b) -> a + "\n\n---\n\n" + b)
				.orElse("");

			String systemPrompt = SYSTEM_PROMPT_TEMPLATE.formatted(context);
			String userPrompt = "Subject: " + safe(subject) + "\n\nCustomer message:\n" + safe(body);

			KnowledgeBaseAnswer result = chatClient.prompt()
				.system(systemPrompt)
				.user(userPrompt)
				.call()
				.entity(KnowledgeBaseAnswer.class);

			if (result == null || !result.canAnswer() || !StringUtils.hasText(result.answer())) {
				log.info("AI could not confidently answer from knowledge base; escalating to admin");
				return AutoResponseResult.notAnswered();
			}

			return AutoResponseResult.answered(result.answer());
		} catch (Exception ex) {
			log.warn("AI auto-response failed; escalating to admin. subject={}", subject, ex);
			return AutoResponseResult.notAnswered();
		}
	}

	private static String safe(String value) {
		return value != null ? value : "";
	}

}
