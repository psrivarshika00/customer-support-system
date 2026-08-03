package com.customersupport.backend.auth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminSeederTest {

	@Mock
	private AdminRepository adminRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	private AdminSeeder adminSeeder;

	private AdminSeeder seederWithCredentials(String username, String password) {
		AdminSeeder seeder = new AdminSeeder(adminRepository, passwordEncoder);
		ReflectionTestUtils.setField(seeder, "seedUsername", username);
		ReflectionTestUtils.setField(seeder, "seedPassword", password);
		return seeder;
	}

	@Test
	void run_seedsAdmin_whenNoAdminsExist() throws Exception {
		adminSeeder = seederWithCredentials("admin", "admin123");
		when(adminRepository.count()).thenReturn(0L);
		when(passwordEncoder.encode("admin123")).thenReturn("encoded-password");

		adminSeeder.run();

		ArgumentCaptor<Admin> captor = ArgumentCaptor.forClass(Admin.class);
		verify(adminRepository).save(captor.capture());
		assertThat(captor.getValue().getUsername()).isEqualTo("admin");
		assertThat(captor.getValue().getPassword()).isEqualTo("encoded-password");
	}

	@Test
	void run_doesNothing_whenAdminsAlreadyExist() throws Exception {
		adminSeeder = seederWithCredentials("admin", "admin123");
		when(adminRepository.count()).thenReturn(1L);

		adminSeeder.run();

		verify(adminRepository, never()).save(org.mockito.ArgumentMatchers.any());
	}

}
