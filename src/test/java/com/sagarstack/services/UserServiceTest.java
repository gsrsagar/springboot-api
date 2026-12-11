package com.sagarstack.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sagarstack.entities.User;
import com.sagarstack.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@Mock
	private UserRepository repo;

	@InjectMocks
	private UserService userService;

	@Test
	void addUser_savesAndFlushes() {
		User u = new User("Sagar", "s@test.com");
		when(repo.saveAndFlush(u)).thenReturn(u);
		assertEquals(u, userService.addUser(u));
	}

	@Test
	void deleteUser_found_returnsTrue() throws Exception {
		when(repo.findById(1L)).thenReturn(Optional.of(new User()));
		assertTrue(userService.deleteUser(1L));
		verify(repo).deleteById(1L);
	}

	@Test
	@SuppressWarnings("unchecked")
	void deleteUser_nullValue_throwsException() {
		Optional<User> opt = mock(Optional.class);
		when(opt.get()).thenReturn(null);
		when(repo.findById(1L)).thenReturn(opt);

		assertThrows(Exception.class, () -> userService.deleteUser(1L));
	}

	@Test
	void getById_found_returnsUser() throws Exception {
		User u = new User("Sagar", "s@test.com");
		when(repo.findById(1L)).thenReturn(Optional.of(u));
		assertEquals(u, userService.getById(1L));
	}

	@Test
	@SuppressWarnings("unchecked")
	void getById_nullValue_throwsException() {
		Optional<User> opt = mock(Optional.class);
		when(opt.get()).thenReturn(null);
		when(repo.findById(1L)).thenReturn(opt);

		assertThrows(Exception.class, () -> userService.getById(1L));
	}

	@Test
	void getAllUsers_returnsList() {
		when(repo.findAll()).thenReturn(List.of(new User()));
		assertEquals(1, userService.getAllUsers().size());
	}

	@Test
	void updateUser_found_updatesAndSaves() throws Exception {
		User existing = new User("Old", "old@test.com");
		User body = new User("New", "new@test.com");
		body.setAddress("NewAddr");
		when(repo.findById(1L)).thenReturn(Optional.of(existing));

		User updated = userService.updateUser(1L, body);
		assertEquals("New", updated.getName());
		assertEquals("new@test.com", updated.getEmail());
		assertEquals("NewAddr", updated.getAddress());
		verify(repo).saveAndFlush(existing);
	}

	@Test
	@SuppressWarnings("unchecked")
	void updateUser_nullValue_throwsException() {
		Optional<User> opt = mock(Optional.class);
		when(opt.get()).thenReturn(null);
		when(repo.findById(1L)).thenReturn(opt);

		assertThrows(Exception.class, () -> userService.updateUser(1L, new User()));
	}
}
