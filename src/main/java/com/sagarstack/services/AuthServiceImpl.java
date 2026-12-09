package com.sagarstack.services;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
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

import jakarta.transaction.Transactional;

@Service
@Transactional
public class AuthServiceImpl implements IAuthService {

	private final UserRepository userRepository;
	private final PasswordHashingService passwordHashingService;
	private final JwtTokenService jwtTokenService;

	public AuthServiceImpl(
			UserRepository userRepository,
			PasswordHashingService passwordHashingService,
			JwtTokenService jwtTokenService) {
		this.userRepository = userRepository;
		this.passwordHashingService = passwordHashingService;
		this.jwtTokenService = jwtTokenService;
	}

	@Override
	public AuthResponse register(RegisterRequest request) {
		if (request.email() == null || request.email().isBlank()
				|| request.password() == null || request.password().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password are required");
		}
		if (userRepository.findByEmail(request.email()).isPresent()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
		}

		String salt = passwordHashingService.generateSalt();
		String hash = passwordHashingService.hashPassword(request.password(), salt);

		User user = new User();
		user.setName(request.name());
		user.setEmail(request.email());
		user.setAddress(request.address());
		user.setPasswordSalt(salt);
		user.setPasswordHash(hash);
		user.setRole(request.role() != null ? request.role() : Role.USER);

		User savedUser = userRepository.save(user);
		String accessToken = jwtTokenService.generateAccessToken(savedUser);
		String refreshToken = jwtTokenService.generateRefreshToken(savedUser);

		return new AuthResponse(accessToken, refreshToken, "Bearer", savedUser.getEmail(), savedUser.getRole().name());
	}

	@Override
	public AuthResponse login(LoginRequest request) {
		User user = userRepository.findByEmail(request.email())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

		if (!passwordHashingService.matches(request.password(), user.getPasswordSalt(), user.getPasswordHash())) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
		}

		String accessToken = jwtTokenService.generateAccessToken(user);
		String refreshToken = jwtTokenService.generateRefreshToken(user);

		return new AuthResponse(accessToken, refreshToken, "Bearer", user.getEmail(), user.getRole().name());
	}

	@Override
	public AuthResponse refreshToken(RefreshTokenRequest request) {
		if (request.refreshToken() == null || request.refreshToken().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Refresh token is required");
		}

		try {
			Jwt jwt = jwtTokenService.validateAndDecode(request.refreshToken());
			if (!"refresh".equals(jwt.getClaimAsString("token_type"))) {
				throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token type");
			}

			String email = jwt.getSubject();
			User user = userRepository.findByEmail(email)
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

			// Rotate refresh token
			jwtTokenService.revokeToken(request.refreshToken());
			String newAccessToken = jwtTokenService.generateAccessToken(user);
			String newRefreshToken = jwtTokenService.generateRefreshToken(user);

			return new AuthResponse(newAccessToken, newRefreshToken, "Bearer", user.getEmail(), user.getRole().name());
		} catch (JwtException e) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
		}
	}

	@Override
	public void logout(String accessToken, String refreshToken) {
		jwtTokenService.revokeToken(accessToken);
		jwtTokenService.revokeToken(refreshToken);
	}

	@Override
	public void deleteAccount(String email, String accessToken) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		userRepository.deleteById(user.getId());
		jwtTokenService.revokeToken(accessToken);
	}
}
