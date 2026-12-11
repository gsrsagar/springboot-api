package com.sagarstack.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sagarstack.entities.Employee;
import com.sagarstack.repositories.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

	@Mock
	private EmployeeRepository repo;

	@InjectMocks
	private EmployeeService service;

	@Test
	void saveEmployee_returnsSaved() {
		Employee e = new Employee();
		when(repo.save(e)).thenReturn(e);
		assertEquals(e, service.saveEmployee(e));
	}

	@Test
	void findByName_returnsNull() {
		assertNull(service.findByName("Sagar"));
	}

	@Test
	void findALl_returnsList() {
		when(repo.findAll()).thenReturn(List.of(new Employee()));
		assertEquals(1, service.findALl().size());
	}
}
