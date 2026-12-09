package com.sagarstack.security;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import com.sagarstack.entities.User;

@Service
public class JwtTokenService {

	private final JwtEncoder jwtEncoder;
	private final JwtDecoder jwtDecoder;
	private final long accessTokenExpirationSeconds;
	private final long refreshTokenExpirationSeconds;

	// Stores revoked token IDs (jti) mapped to their expiration time
	private final Map<String, Instant> revokedTokens = new ConcurrentHashMap<>();

	public JwtTokenService(
			JwtEncoder jwtEncoder,
			JwtDecoder jwtDecoder,
			@Value("${jwt.access-token-expiration-seconds:900}") long accessTokenExpirationSeconds,
			@Value("${jwt.refresh-token-expiration-seconds:604800}") long refreshTokenExpirationSeconds) {
		this.jwtEncoder = jwtEncoder;
		this.jwtDecoder = jwtDecoder;
		this.accessTokenExpirationSeconds = accessTokenExpirationSeconds;
		this.refreshTokenExpirationSeconds = refreshTokenExpirationSeconds;
	}

	public String generateAccessToken(User user) {
		return generateToken(user, "access", accessTokenExpirationSeconds);
	}

	public String generateRefreshToken(User user) {
		return generateToken(user, "refresh", refreshTokenExpirationSeconds);
	}

	private String generateToken(User user, String tokenType, long expirationSeconds) {
		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer("springboot-api")
				.issuedAt(now)
				.expiresAt(now.plusSeconds(expirationSeconds))
				.subject(user.getEmail())
				.id(UUID.randomUUID().toString())
				.claim("userId", user.getId())
				.claim("role", user.getRole().name())
				.claim("token_type", tokenType)
				.build();

		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

	public Jwt validateAndDecode(String token) {
		Jwt jwt = jwtDecoder.decode(token);
		String jti = jwt.getId();
		if (jti != null && isTokenRevoked(jti)) {
			throw new JwtException("Token has been revoked (logged out)");
		}
		return jwt;
	}

	public void revokeToken(String token) {
		if (token == null || token.isBlank()) {
			return;
		}
		try {
			Jwt jwt = jwtDecoder.decode(token);
			String jti = jwt.getId();
			Instant expiresAt = jwt.getExpiresAt();
			if (jti != null) {
				revokedTokens.put(jti, expiresAt != null ? expiresAt : Instant.now().plusSeconds(refreshTokenExpirationSeconds));
			}
			cleanupExpiredRevocations();
		} catch (JwtException ignored) {
			// Token already invalid or expired
		}
	}

	public boolean isTokenRevoked(String jti) {
		Instant expiry = revokedTokens.get(jti);
		if (expiry == null) {
			return false;
		}
		if (expiry.isBefore(Instant.now())) {
			revokedTokens.remove(jti);
			return false;
		}
		return true;
	}

	private void cleanupExpiredRevocations() {
		Instant now = Instant.now();
		revokedTokens.entrySet().removeIf(entry -> entry.getValue().isBefore(now));
	}
}
