package com.sagarstack.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.server.ResponseStatusException;

import com.sagarstack.dtos.AuthDtos.AuthResponse;
import com.sagarstack.dtos.AuthDtos.LoginRequest;
import com.sagarstack.dtos.AuthDtos.RefreshTokenRequest;
import com.sagarstack.dtos.AuthDtos.RegisterRequest;
import com.sagarstack.entities.Role;
import com.sagarstack.entities.User;
import com.sagarstack.repositories.UserRepository;
import com.sagarstack.security.JwtTokenService;
import com.sagarstack.security.PasswordHashingService;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

	@Mock
	private UserRepository userRepository;
	@Mock
	private PasswordHashingService passwordHashingService;
	@Mock
	private JwtTokenService jwtTokenService;

	@InjectMocks
	private AuthServiceImpl authService;

	@Test
	void register_success_withRole() {
		RegisterRequest req = new RegisterRequest("Sagar", "s@test.com", "Addr", "pass", Role.ADMIN);
		when(userRepository.findByEmail("s@test.com")).thenReturn(Optional.empty());
		when(passwordHashingService.generateSalt()).thenReturn("salt");
		when(passwordHashingService.hashPassword("pass", "salt")).thenReturn("hash");
		when(userRepository.save(any(User.class))).thenAnswer(inv -> {
			User u = inv.getArgument(0);
			u.setId(1L);
			return u;
		});
		when(jwtTokenService.generateAccessToken(any(User.class))).thenReturn("acc");
		when(jwtTokenService.generateRefreshToken(any(User.class))).thenReturn("ref");

		AuthResponse resp = authService.register(req);
		assertEquals("acc", resp.accessToken());
		assertEquals("ADMIN", resp.role());
	}

	@Test
	void register_success_defaultRoleUser() {
		RegisterRequest req = new RegisterRequest("Sagar", "s@test.com", "Addr", "pass", null);
		when(userRepository.findByEmail("s@test.com")).thenReturn(Optional.empty());
		when(passwordHashingService.generateSalt()).thenReturn("salt");
		when(passwordHashingService.hashPassword("pass", "salt")).thenReturn("hash");
		when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
		when(jwtTokenService.generateAccessToken(any(User.class))).thenReturn("acc");
		when(jwtTokenService.generateRefreshToken(any(User.class))).thenReturn("ref");

		AuthResponse resp = authService.register(req);
		assertEquals("USER", resp.role());
	}

	@Test
	void register_missingEmailOrPassword_throwsBadRequest() {
		assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
				() -> authService.register(new RegisterRequest("n", null, "a", "p", null))).getStatusCode());
		assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
				() -> authService.register(new RegisterRequest("n", " ", "a", "p", null))).getStatusCode());
		assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
				() -> authService.register(new RegisterRequest("n", "e@t.com", "a", null, null))).getStatusCode());
		assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
				() -> authService.register(new RegisterRequest("n", "e@t.com", "a", " ", null))).getStatusCode());
	}

	@Test
	void register_duplicateEmail_throwsConflict() {
		when(userRepository.findByEmail("s@test.com")).thenReturn(Optional.of(new User()));
		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> authService.register(new RegisterRequest("Sagar", "s@test.com", "Addr", "pass", Role.USER)));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
	}

	@Test
	void login_success() {
		User u = new User("Sagar", "s@test.com");
		u.setPasswordSalt("salt");
		u.setPasswordHash("hash");
		u.setRole(Role.USER);
		when(userRepository.findByEmail("s@test.com")).thenReturn(Optional.of(u));
		when(passwordHashingService.matches("pass", "salt", "hash")).thenReturn(true);
		when(jwtTokenService.generateAccessToken(u)).thenReturn("acc");
		when(jwtTokenService.generateRefreshToken(u)).thenReturn("ref");

		AuthResponse resp = authService.login(new LoginRequest("s@test.com", "pass"));
		assertEquals("acc", resp.accessToken());
	}

	@Test
	void login_userNotFound_throwsUnauthorized() {
		when(userRepository.findByEmail("s@test.com")).thenReturn(Optional.empty());
		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> authService.login(new LoginRequest("s@test.com", "pass")));
		assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
	}

	@Test
	void login_wrongPassword_throwsUnauthorized() {
		User u = new User("Sagar", "s@test.com");
		u.setPasswordSalt("salt");
		u.setPasswordHash("hash");
		when(userRepository.findByEmail("s@test.com")).thenReturn(Optional.of(u));
		when(passwordHashingService.matches("bad", "salt", "hash")).thenReturn(false);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> authService.login(new LoginRequest("s@test.com", "bad")));
		assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
	}

	@Test
	void refreshToken_success() {
		Jwt jwt = mock(Jwt.class);
		when(jwt.getClaimAsString("token_type")).thenReturn("refresh");
		when(jwt.getSubject()).thenReturn("s@test.com");
		when(jwtTokenService.validateAndDecode("ref")).thenReturn(jwt);

		User u = new User("Sagar", "s@test.com");
		u.setRole(Role.USER);
		when(userRepository.findByEmail("s@test.com")).thenReturn(Optional.of(u));
		when(jwtTokenService.generateAccessToken(u)).thenReturn("newAcc");
		when(jwtTokenService.generateRefreshToken(u)).thenReturn("newRef");

		AuthResponse resp = authService.refreshToken(new RefreshTokenRequest("ref"));
		assertEquals("newAcc", resp.accessToken());
		verify(jwtTokenService).revokeToken("ref");
	}

	@Test
	void refreshToken_blankOrNull_throwsBadRequest() {
		assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
				() -> authService.refreshToken(new RefreshTokenRequest(null))).getStatusCode());
		assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
				() -> authService.refreshToken(new RefreshTokenRequest(" "))).getStatusCode());
	}

	@Test
	void refreshToken_wrongTokenType_throwsUnauthorized() {
		Jwt jwt = mock(Jwt.class);
		when(jwt.getClaimAsString("token_type")).thenReturn("access");
		when(jwtTokenService.validateAndDecode("acc")).thenReturn(jwt);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> authService.refreshToken(new RefreshTokenRequest("acc")));
		assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
	}

	@Test
	void refreshToken_userNotFound_throwsUnauthorized() {
		Jwt jwt = mock(Jwt.class);
		when(jwt.getClaimAsString("token_type")).thenReturn("refresh");
		when(jwt.getSubject()).thenReturn("missing@test.com");
		when(jwtTokenService.validateAndDecode("ref")).thenReturn(jwt);
		when(userRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> authService.refreshToken(new RefreshTokenRequest("ref")));
		assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
	}

	@Test
	void refreshToken_jwtException_throwsUnauthorized() {
		when(jwtTokenService.validateAndDecode("bad")).thenThrow(new JwtException("expired"));
		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> authService.refreshToken(new RefreshTokenRequest("bad")));
		assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
	}

	@Test
	void logout_revokesBothTokens() {
		authService.logout("acc", "ref");
		verify(jwtTokenService).revokeToken("acc");
		verify(jwtTokenService).revokeToken("ref");
	}

	@Test
	void deleteAccount_success() {
		User u = new User("Sagar", "s@test.com");
		u.setId(7L);
		when(userRepository.findByEmail("s@test.com")).thenReturn(Optional.of(u));

		authService.deleteAccount("s@test.com", "acc");
		verify(userRepository).deleteById(7L);
		verify(jwtTokenService).revokeToken("acc");
	}

	@Test
	void deleteAccount_notFound_throwsNotFound() {
		when(userRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());
		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> authService.deleteAccount("missing@test.com", "acc"));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}
}
