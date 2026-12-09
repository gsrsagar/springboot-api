package com.sagarstack.dtos;

import com.sagarstack.entities.Role;

public class AuthDtos {

	public record RegisterRequest(
			String name,
			String email,
			String address,
			String password,
			Role role) {
	}

	public record LoginRequest(
			String email,
			String password) {
	}

	public record RefreshTokenRequest(
			String refreshToken) {
	}

	public record LogoutRequest(
			String refreshToken) {
	}

	public record AuthResponse(
			String accessToken,
			String refreshToken,
			String tokenType,
			String email,
			String role) {
	}
}
