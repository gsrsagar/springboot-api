package com.sagarstack.controllers;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sagarstack.dtos.AuthDtos.AuthResponse;
import com.sagarstack.dtos.AuthDtos.LoginRequest;
import com.sagarstack.dtos.AuthDtos.LogoutRequest;
import com.sagarstack.dtos.AuthDtos.RefreshTokenRequest;
import com.sagarstack.dtos.AuthDtos.RegisterRequest;
import com.sagarstack.services.IAuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
 // Lines covered - 100
// Branch Coversge - 100	
	// Over all covedo ahe - 100
	private final IAuthService authService;

	public AuthController(IAuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
	}

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
		return ResponseEntity.ok(authService.login(request));
	}

	@PostMapping("/refresh")
	public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshTokenRequest request) {
		return ResponseEntity.ok(authService.refreshToken(request));
	}

	@PostMapping("/logout")
	public ResponseEntity<Map<String, String>> logout(
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader,
			@RequestBody(required = false) LogoutRequest request) {
		String accessToken = extractBearerToken(authHeader);
		String refreshToken = request != null ? request.refreshToken() : null;
		authService.logout(accessToken, refreshToken);
		return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
	}

	@DeleteMapping("/account")
	public ResponseEntity<Map<String, String>> deleteAccount(
			Authentication authentication,
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
		String accessToken = extractBearerToken(authHeader);
		authService.deleteAccount(authentication.getName(), accessToken);
		return ResponseEntity.ok(Map.of("message", "Account deleted successfully"));
	}

	private String extractBearerToken(String authHeader) {
		if (authHeader != null && authHeader.startsWith("Bearer ")) {
			return authHeader.substring(7);
		}
		return null;
	}
}
