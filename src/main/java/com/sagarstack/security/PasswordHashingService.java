package com.sagarstack.security;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.springframework.stereotype.Service;

@Service
public class PasswordHashingService {

	private static final int SALT_BYTES = 16;
	private static final int ITERATIONS = 65536;
	private static final int KEY_LENGTH = 256;
	private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

	private final SecureRandom secureRandom = new SecureRandom();

	public String generateSalt() {
		byte[] salt = new byte[SALT_BYTES];
		secureRandom.nextBytes(salt);
		return Base64.getEncoder().encodeToString(salt);
	}

	public String hashPassword(String rawPassword, String base64Salt) {
		try {
			byte[] salt = Base64.getDecoder().decode(base64Salt);
			PBEKeySpec spec = new PBEKeySpec(rawPassword.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
			SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
			byte[] hash = factory.generateSecret(spec).getEncoded();
			return Base64.getEncoder().encodeToString(hash);
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			throw new IllegalStateException("Failed to hash password", e);
		}
	}

	public boolean matches(String rawPassword, String base64Salt, String expectedHash) {
		if (rawPassword == null || base64Salt == null || expectedHash == null) {
			return false;
		}
		String computedHash = hashPassword(rawPassword, base64Salt);
		return MessageDigest.isEqual(
				Base64.getDecoder().decode(computedHash),
				Base64.getDecoder().decode(expectedHash));
	}
}
