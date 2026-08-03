package com.customersupport.backend.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

	private final AdminRepository adminRepository;
	private final PasswordEncoder passwordEncoder;

	@Value("${app.admin.username}")
	private String seedUsername;

	@Value("${app.admin.password}")
	private String seedPassword;

	public AdminSeeder(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
		this.adminRepository = adminRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(String... args) {
		if (adminRepository.count() == 0) {
			Admin admin = new Admin();
			admin.setUsername(seedUsername);
			admin.setPassword(passwordEncoder.encode(seedPassword));
			adminRepository.save(admin);
			log.info("Seeded initial admin user '{}'", seedUsername);
		}
	}

}
