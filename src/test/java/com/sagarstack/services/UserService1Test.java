package com.sagarstack.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.sagarstack.entities.User;

class UserService1Test {

	private final UserService1 service = new UserService1();

	@Test
	void allMethods_returnDefaults() throws Exception {
		assertNull(service.addUser(new User()));
		assertFalse(service.deleteUser(1L));
		assertNull(service.getById(1L));
		assertTrue(service.getAllUsers().isEmpty());
		assertNull(service.updateUser(1L, new User()));
	}
}
