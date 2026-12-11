package com.sagarstack.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHashingServiceTest {

	private final PasswordHashingService service = new PasswordHashingService();

	@Test
	void generateSalt_and_hashPassword_and_matches() {
		String salt = service.generateSalt();
		assertNotNull(salt);

		String hash = service.hashPassword("secret123", salt);
		assertNotNull(hash);
		assertNotEquals("secret123", hash);

		assertTrue(service.matches("secret123", salt, hash));
		assertFalse(service.matches("wrong", salt, hash));
		assertFalse(service.matches(null, salt, hash));
		assertFalse(service.matches("secret123", null, hash));
		assertFalse(service.matches("secret123", salt, null));
	}
}
