package com.customersupport.backend.config;

import com.sendgrid.SendGrid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MailConfig {

	@Bean
	@ConditionalOnProperty(prefix = "app.mail", name = "provider", havingValue = "sendgrid")
	public SendGrid sendGridClient(@Value("${app.mail.sendgrid.api-key}") String apiKey) {
		return new SendGrid(apiKey);
	}

}
