package com.customersupport.backend.auth;

import java.util.Optional;

import com.customersupport.backend.HealthController;
import com.customersupport.backend.config.SecurityConfig;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercises the real security filter chain, authentication manager and controller together.
 * The database is mocked out at the repository boundary so no real MySQL is required.
 */
@WebMvcTest(controllers = { AuthController.class, HealthController.class })
@Import({ SecurityConfig.class, AdminUserDetailsService.class })
class AuthControllerIntegrationTest {

	private static final String USERNAME = "testadmin";
	private static final String PASSWORD = "password123";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@MockitoBean
	private AdminRepository adminRepository;

	@BeforeEach
	void seedAdmin() {
		Admin admin = new Admin();
		admin.setUsername(USERNAME);
		admin.setPassword(passwordEncoder.encode(PASSWORD));
		when(adminRepository.findByUsername(eq(USERNAME))).thenReturn(Optional.of(admin));
		// any other username is left unstubbed; Mockito returns Optional.empty() by default
	}

	@Test
	void health_isAccessibleWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/api/health"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void me_returns401_withoutSession() throws Exception {
		mockMvc.perform(get("/api/auth/me"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void login_returns401_withWrongPassword() throws Exception {
		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"" + USERNAME + "\",\"password\":\"wrong\"}"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void login_thenMe_returnsAuthenticatedUsername() throws Exception {
		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"" + USERNAME + "\",\"password\":\"" + PASSWORD + "\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.username").value(USERNAME))
			.andReturn();

		mockMvc.perform(get("/api/auth/me")
				.session((org.springframework.mock.web.MockHttpSession) loginResult.getRequest().getSession()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.username").value(USERNAME));
	}

	@Test
	void logout_thenMe_returns401() throws Exception {
		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"" + USERNAME + "\",\"password\":\"" + PASSWORD + "\"}"))
			.andExpect(status().isOk())
			.andReturn();
		org.springframework.mock.web.MockHttpSession session =
			(org.springframework.mock.web.MockHttpSession) loginResult.getRequest().getSession();

		mockMvc.perform(post("/api/auth/logout").session(session))
			.andExpect(status().isOk());

		mockMvc.perform(get("/api/auth/me").session(session))
			.andExpect(status().isUnauthorized());
	}

}
