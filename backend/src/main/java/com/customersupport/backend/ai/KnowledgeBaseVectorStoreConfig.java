package com.customersupport.backend.ai;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

/**
 * Indexes the static knowledge base file into an in-memory vector store at startup.
 * Chunked per "## " section rather than by token count, since the file is small and
 * each section is a self-contained topic - splitting further would only fragment
 * context that the auto-responder needs whole.
 */
@Configuration
public class KnowledgeBaseVectorStoreConfig {

	private static final Logger log = LoggerFactory.getLogger(KnowledgeBaseVectorStoreConfig.class);
	private static final Pattern SECTION_HEADER = Pattern.compile("(?m)^##\\s+(.+)$");

	@Bean
	public VectorStore knowledgeBaseVectorStore(EmbeddingModel embeddingModel) throws Exception {
		Resource resource = new ClassPathResource("knowledge-base-short.md");
		String content = resource.getContentAsString(StandardCharsets.UTF_8);

		List<Document> documents = splitIntoSections(content);

		SimpleVectorStore store = SimpleVectorStore.builder(embeddingModel).build();
		store.add(documents);

		log.info("Indexed {} knowledge base section(s): {}", documents.size(),
			documents.stream().map(doc -> doc.getMetadata().get("section")).toList());

		return store;
	}

	private List<Document> splitIntoSections(String content) {
		List<Document> documents = new ArrayList<>();
		Matcher matcher = SECTION_HEADER.matcher(content);

		List<Integer> starts = new ArrayList<>();
		List<String> headings = new ArrayList<>();
		while (matcher.find()) {
			starts.add(matcher.start());
			headings.add(matcher.group(1).trim());
		}

		for (int i = 0; i < starts.size(); i++) {
			int sectionStart = starts.get(i);
			int sectionEnd = (i + 1 < starts.size()) ? starts.get(i + 1) : content.length();
			String sectionText = content.substring(sectionStart, sectionEnd).trim();
			documents.add(new Document(sectionText, Map.of("section", headings.get(i))));
		}

		return documents;
	}

}
