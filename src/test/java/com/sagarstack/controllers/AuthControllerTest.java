package com.sagarstack.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import com.sagarstack.dtos.AuthDtos.AuthResponse;
import com.sagarstack.dtos.AuthDtos.LoginRequest;
import com.sagarstack.dtos.AuthDtos.LogoutRequest;
import com.sagarstack.dtos.AuthDtos.RefreshTokenRequest;
import com.sagarstack.dtos.AuthDtos.RegisterRequest;
import com.sagarstack.entities.Role;
import com.sagarstack.services.IAuthService;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

	@Mock
	private IAuthService authService;

	@InjectMocks
	private AuthController authController;

	@Test
	void register_returnsCreated() {
		RegisterRequest req = new RegisterRequest("Sagar", "sagar@test.com", "Addr", "pass", Role.USER);
		AuthResponse expected = new AuthResponse("acc", "ref", "Bearer", "sagar@test.com", "USER");
		when(authService.register(req)).thenReturn(expected);

		ResponseEntity<AuthResponse> resp = authController.register(req);
		assertEquals(HttpStatus.CREATED, resp.getStatusCode());
		assertEquals(expected, resp.getBody());
	}

	@Test
	void login_returnsOk() {
		LoginRequest req = new LoginRequest("sagar@test.com", "pass");
		AuthResponse expected = new AuthResponse("acc", "ref", "Bearer", "sagar@test.com", "USER");
		when(authService.login(req)).thenReturn(expected);

		ResponseEntity<AuthResponse> resp = authController.login(req);
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals(expected, resp.getBody());
	}

	@Test
	void refresh_returnsOk() {
		RefreshTokenRequest req = new RefreshTokenRequest("ref");
		AuthResponse expected = new AuthResponse("newAcc", "newRef", "Bearer", "sagar@test.com", "USER");
		when(authService.refreshToken(req)).thenReturn(expected);

		ResponseEntity<AuthResponse> resp = authController.refresh(req);
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals(expected, resp.getBody());
	}

	@Test
	void logout_withBearerAndBody_revokesBoth() {
		LogoutRequest req = new LogoutRequest("refToken");
		ResponseEntity<Map<String, String>> resp = authController.logout("Bearer accToken", req);
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals("Logged out successfully", resp.getBody().get("message"));
		verify(authService).logout("accToken", "refToken");
	}

	@Test
	void logout_withoutBearerAndNullBody_passesNulls() {
		ResponseEntity<Map<String, String>> resp = authController.logout("Basic xyz", null);
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		verify(authService).logout(null, null);
	}

	@Test
	void logout_nullHeader_passesNullAccessToken() {
		ResponseEntity<Map<String, String>> resp = authController.logout(null, new LogoutRequest("ref"));
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		verify(authService).logout(null, "ref");
	}

	@Test
	void deleteAccount_callsServiceAndReturnsOk() {
		Authentication auth = mock(Authentication.class);
		when(auth.getName()).thenReturn("sagar@test.com");

		ResponseEntity<Map<String, String>> resp = authController.deleteAccount(auth, "Bearer accToken");
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals("Account deleted successfully", resp.getBody().get("message"));
		verify(authService).deleteAccount("sagar@test.com", "accToken");
	}
}
