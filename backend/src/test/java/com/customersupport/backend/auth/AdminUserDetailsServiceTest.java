package com.customersupport.backend.auth;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserDetailsServiceTest {

	@Mock
	private AdminRepository adminRepository;

	private AdminUserDetailsService userDetailsService;

	@Test
	void loadUserByUsername_returnsUserDetails_whenAdminExists() {
		userDetailsService = new AdminUserDetailsService(adminRepository);
		Admin admin = new Admin();
		admin.setUsername("testadmin");
		admin.setPassword("encoded-password");
		when(adminRepository.findByUsername("testadmin")).thenReturn(Optional.of(admin));

		UserDetails result = userDetailsService.loadUserByUsername("testadmin");

		assertThat(result.getUsername()).isEqualTo("testadmin");
		assertThat(result.getPassword()).isEqualTo("encoded-password");
		assertThat(result.getAuthorities())
			.extracting(Object::toString)
			.containsExactly("ROLE_ADMIN");
	}

	@Test
	void loadUserByUsername_throws_whenAdminNotFound() {
		userDetailsService = new AdminUserDetailsService(adminRepository);
		when(adminRepository.findByUsername("missing")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> userDetailsService.loadUserByUsername("missing"))
			.isInstanceOf(UsernameNotFoundException.class);
	}

}
