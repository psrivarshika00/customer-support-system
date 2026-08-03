package com.customersupport.backend.auth;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import com.customersupport.backend.auth.dto.LoginRequest;
import com.customersupport.backend.auth.dto.MeResponse;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

	@Mock
	private AuthenticationManager authenticationManager;

	private AuthController authController;

	private final MockHttpServletRequest request = new MockHttpServletRequest();
	private final MockHttpServletResponse response = new MockHttpServletResponse();

	@Test
	void login_returnsUsernameAndCreatesSession_onValidCredentials() {
		authController = new AuthController(authenticationManager);
		Authentication authenticated = new UsernamePasswordAuthenticationToken(
			"testadmin", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
		when(authenticationManager.authenticate(any())).thenReturn(authenticated);

		ResponseEntity<?> result = authController.login(
			new LoginRequest("testadmin", "secret"), request, response);

		assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(request.getSession(false)).isNotNull();
	}

	@Test
	void login_returns401_onInvalidCredentials() {
		authController = new AuthController(authenticationManager);
		when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad credentials"));

		ResponseEntity<?> result = authController.login(
			new LoginRequest("testadmin", "wrong"), request, response);

		assertThat(result.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
	}

	@Test
	void me_returnsUsername_whenAuthenticated() {
		authController = new AuthController(authenticationManager);
		Authentication authenticated = new UsernamePasswordAuthenticationToken(
			"testadmin", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

		ResponseEntity<MeResponse> result = authController.me(authenticated);

		assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(result.getBody().username()).isEqualTo("testadmin");
	}

	@Test
	void me_returns401_whenNotAuthenticated() {
		authController = new AuthController(authenticationManager);

		ResponseEntity<MeResponse> result = authController.me(null);

		assertThat(result.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
	}

	@Test
	void logout_invalidatesSessionAndClearsCookie() {
		authController = new AuthController(authenticationManager);
		request.getSession(true);
		SecurityContextHolder.getContext().setAuthentication(
			new UsernamePasswordAuthenticationToken("testadmin", null, List.of()));

		ResponseEntity<Void> result = authController.logout(request, response);

		assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(request.getSession(false)).isNull();
		assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
		assertThat(response.getCookie("JSESSIONID").getMaxAge()).isEqualTo(0);
	}

}
