package com.sagarstack.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.sagarstack.dtos.UserRequestDTO;
import com.sagarstack.dtos.UserResponse;
import com.sagarstack.entities.User;
import com.sagarstack.services.IUserService;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

	@Mock
	private IUserService service;

	@InjectMocks
	private UserController userController;

	@Test
	void getUsers_success() {
		when(service.getAllUsers()).thenReturn(List.of(new User("Sagar", "s@test.com")));
		ResponseEntity<UserResponse> resp = userController.getUsers();
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals(200, resp.getBody().getStatusCode());
	}

	@Test
	void getUsers_exception_returns500() {
		when(service.getAllUsers()).thenThrow(new RuntimeException("db error"));
		ResponseEntity<UserResponse> resp = userController.getUsers();
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
		assertEquals("db error", resp.getBody().getErrorMessage());
	}

	@Test
	void deleteById_validAndDeleted() throws Exception {
		when(service.deleteUser(1L)).thenReturn(true);
		ResponseEntity<UserResponse> resp = userController.deleteById(1L);
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals(200, resp.getBody().getStatusCode());
	}

	@Test
	void deleteById_validAndNotDeleted() throws Exception {
		when(service.deleteUser(1L)).thenReturn(false);
		ResponseEntity<UserResponse> resp = userController.deleteById(1L);
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals(404, resp.getBody().getStatusCode());
	}

	@Test
	void deleteById_exception_returns500() throws Exception {
		when(service.deleteUser(1L)).thenThrow(new RuntimeException("err"));
		ResponseEntity<UserResponse> resp = userController.deleteById(1L);
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
	}

	@Test
	void deleteById_invalidId_returnsNoContent() {
		ResponseEntity<UserResponse> resp = userController.deleteById(0L);
		assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());
	}

	@Test
	void getUserById_valid_returnsOk() throws Exception {
		when(service.getById(1L)).thenReturn(new User("Sagar", "s@test.com"));
		ResponseEntity<UserResponse> resp = userController.getUserById(1L);
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals(1, resp.getBody().getUsers().size());
	}

	@Test
	void getUserById_exception_returns500() throws Exception {
		when(service.getById(1L)).thenThrow(new RuntimeException("not found"));
		ResponseEntity<UserResponse> resp = userController.getUserById(1L);
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
	}

	@Test
	void getUserById_invalidId_returnsNoContent() {
		ResponseEntity<UserResponse> resp = userController.getUserById(-1L);
		assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());
	}

	@Test
	void createUser_valid_returnsCreated() {
		UserRequestDTO dto = new UserRequestDTO();
		dto.setName("Sagar");
		dto.setEmail("sagar@test.com");
		dto.setAddress("Addr");
		when(service.addUser(any(User.class))).thenReturn(new User("Sagar", "sagar@test.com"));

		ResponseEntity<UserResponse> resp = userController.createUser(dto);
		assertEquals(HttpStatus.CREATED, resp.getStatusCode());
	}

	@Test
	void createUser_invalid_returnsBadRequest() {
		UserRequestDTO dto = new UserRequestDTO();
		dto.setName("");
		dto.setEmail("bad");
		dto.setAddress("");

		ResponseEntity<UserResponse> resp = userController.createUser(dto);
		assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
	}

	@Test
	void updateUser_valid_returnsCreated() throws Exception {
		UserRequestDTO dto = new UserRequestDTO();
		dto.setName("Sagar");
		dto.setEmail("sagar@test.com");
		dto.setAddress("Addr");
		when(service.updateUser(eq(1L), any(User.class))).thenReturn(new User("Sagar", "sagar@test.com"));

		ResponseEntity<UserResponse> resp = userController.updateUser(dto, 1L);
		assertEquals(HttpStatus.CREATED, resp.getStatusCode());
	}

	@Test
	void updateUser_exception_returns500() throws Exception {
		UserRequestDTO dto = new UserRequestDTO();
		dto.setName("Sagar");
		dto.setEmail("sagar@test.com");
		dto.setAddress("Addr");
		when(service.updateUser(eq(1L), any(User.class))).thenThrow(new RuntimeException("err"));

		ResponseEntity<UserResponse> resp = userController.updateUser(dto, 1L);
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
	}

	@Test
	void updateUser_invalidId_returnsBadRequest() {
		UserRequestDTO dto = new UserRequestDTO();
		dto.setName("Sagar");
		dto.setEmail("sagar@test.com");
		dto.setAddress("Addr");

		ResponseEntity<UserResponse> resp = userController.updateUser(dto, 0L);
		assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
	}

	@Test
	void updateUser_invalidDto_returnsBadRequest() {
		UserRequestDTO dto = new UserRequestDTO();
		ResponseEntity<UserResponse> resp = userController.updateUser(dto, 1L);
		assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
	}
}
