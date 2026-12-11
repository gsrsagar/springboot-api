package com.sagarstack.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

class SecurityConfigTest {

	@Test
	void jwtAuthenticationConverter_mapsRoleAndHandlesMissingRole() {
		SecurityConfig config = new SecurityConfig();
		JwtAuthenticationConverter converter = config.jwtAuthenticationConverter();

		Jwt withRole = new Jwt("tok", Instant.now(), Instant.now().plusSeconds(60),
				Map.of("alg", "HS256"), Map.of("sub", "u", "role", "ADMIN"));
		AbstractAuthenticationToken authWithRole = converter.convert(withRole);
		assertTrue(authWithRole.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));

		Jwt withoutRole = new Jwt("tok", Instant.now(), Instant.now().plusSeconds(60),
				Map.of("alg", "HS256"), Map.of("sub", "u"));
		AbstractAuthenticationToken authWithoutRole = converter.convert(withoutRole);
		assertTrue(authWithoutRole.getAuthorities().stream()
				.noneMatch(a -> a.getAuthority().startsWith("ROLE_")));

		Jwt blankRole = new Jwt("tok", Instant.now(), Instant.now().plusSeconds(60),
				Map.of("alg", "HS256"), Map.of("sub", "u", "role", "  "));
		AbstractAuthenticationToken authBlankRole = converter.convert(blankRole);
		assertTrue(authBlankRole.getAuthorities().stream()
				.noneMatch(a -> a.getAuthority().startsWith("ROLE_")));
	}
}
