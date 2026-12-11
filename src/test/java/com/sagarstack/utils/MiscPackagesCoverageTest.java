package com.sagarstack.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.sagarstack.components.UserValidators;
import com.sagarstack.dtos.UserRequestDTO;
import com.sagarstack.errors.CustomFileByIdNotFoundException;

class MiscPackagesCoverageTest {

	@Test
	void userValidator_allBranches() {
		UserValidator validator = new UserValidator();
		assertNotNull(validator);

		UserRequestDTO valid = new UserRequestDTO();
		valid.setName("Sagar");
		valid.setEmail("s@test.com");
		valid.setAddress("Addr");
		assertTrue(UserValidator.validate(valid));

		UserRequestDTO noName = new UserRequestDTO();
		noName.setName("");
		noName.setEmail("s@test.com");
		noName.setAddress("Addr");
		assertFalse(UserValidator.validate(noName));

		UserRequestDTO noEmail = new UserRequestDTO();
		noEmail.setName("Sagar");
		noEmail.setEmail("");
		noEmail.setAddress("Addr");
		assertFalse(UserValidator.validate(noEmail));

		UserRequestDTO noAddr = new UserRequestDTO();
		noAddr.setName("Sagar");
		noAddr.setEmail("s@test.com");
		noAddr.setAddress("");
		assertFalse(UserValidator.validate(noAddr));
	}

	@Test
	void userValidators_and_customException() {
		UserValidators uv = new UserValidators();
		assertTrue(uv.getIsSuccess());

		CustomFileByIdNotFoundException ex = new CustomFileByIdNotFoundException("not found");
		assertEquals("not found", ex.getMessage());
	}
}
