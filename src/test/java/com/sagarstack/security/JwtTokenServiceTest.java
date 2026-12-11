package com.sagarstack.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.sagarstack.entities.Role;
import com.sagarstack.entities.User;

class JwtTokenServiceTest {

	private JwtTokenService jwtTokenService;
	private JwtDecoder decoder;

	@BeforeEach
	void setUp() {
		String secret = "my-super-secret-jwt-key-that-is-at-least-32-bytes-long!";
		SecretKey key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
		JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
		decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
		jwtTokenService = new JwtTokenService(encoder, decoder, 900, 604800);
	}

	@Test
	void generateAndValidateTokens_andRevoke() {
		User user = new User("Sagar", "s@test.com");
		user.setId(1L);
		user.setRole(Role.ADMIN);

		String access = jwtTokenService.generateAccessToken(user);
		String refresh = jwtTokenService.generateRefreshToken(user);
		assertNotNull(access);
		assertNotNull(refresh);

		Jwt decodedAccess = jwtTokenService.validateAndDecode(access);
		assertEquals("s@test.com", decodedAccess.getSubject());
		assertEquals("access", decodedAccess.getClaimAsString("token_type"));

		assertFalse(jwtTokenService.isTokenRevoked("unknown-jti"));

		jwtTokenService.revokeToken(access);
		assertTrue(jwtTokenService.isTokenRevoked(decodedAccess.getId()));
		assertThrows(JwtException.class, () -> jwtTokenService.validateAndDecode(access));
	}

	@Test
	void revokeToken_nullBlankAndInvalid_doesNotThrow() {
		jwtTokenService.revokeToken(null);
		jwtTokenService.revokeToken("   ");
		jwtTokenService.revokeToken("not.a.jwt");
	}

	@Test
	void revokeToken_withoutJtiOrExpiry_andExpiredCleanup() {
		JwtDecoder mockDecoder = mock(JwtDecoder.class);
		JwtEncoder mockEncoder = mock(JwtEncoder.class);
		JwtTokenService svc = new JwtTokenService(mockEncoder, mockDecoder, 900, 604800);

		Jwt noJti = mock(Jwt.class);
		when(noJti.getId()).thenReturn(null);
		when(mockDecoder.decode("no-jti")).thenReturn(noJti);
		svc.revokeToken("no-jti");

		Jwt expiredJwt = mock(Jwt.class);
		when(expiredJwt.getId()).thenReturn("exp-jti");
		when(expiredJwt.getExpiresAt()).thenReturn(Instant.now().minusSeconds(10));
		when(mockDecoder.decode("exp-tok")).thenReturn(expiredJwt);
		svc.revokeToken("exp-tok");
		assertFalse(svc.isTokenRevoked("exp-jti"));

		Jwt noExpJwt = mock(Jwt.class);
		when(noExpJwt.getId()).thenReturn("no-exp-jti");
		when(noExpJwt.getExpiresAt()).thenReturn(null);
		when(mockDecoder.decode("no-exp")).thenReturn(noExpJwt);
		svc.revokeToken("no-exp");
		assertTrue(svc.isTokenRevoked("no-exp-jti"));

		when(mockDecoder.decode("valid-no-jti")).thenReturn(noJti);
		assertEquals(noJti, svc.validateAndDecode("valid-no-jti"));
	}
}
