package com.sagarstack.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sagarstack.entities.Employee;
import com.sagarstack.repositories.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

	@Mock
	private EmployeeRepository employeeRepository;

	@InjectMocks
	private EmployeeController employeeController;

	@Test
	void getAllEmployees_returnsList() {
		Employee e = new Employee();
		e.setId(1L);
		when(employeeRepository.findAll()).thenReturn(List.of(e));

		assertEquals(1, employeeController.getAllEmployees().size());
	}

	@Test
	void getEmployeeById_returnsOptional() {
		Employee e = new Employee();
		e.setId(1L);
		when(employeeRepository.findById(1L)).thenReturn(Optional.of(e));

		assertTrue(employeeController.getEmployeeById(1L).isPresent());
	}

	@Test
	void createEmployee_savesAndReturns() {
		Employee e = new Employee();
		when(employeeRepository.save(e)).thenReturn(e);

		assertEquals(e, employeeController.createEmployee(e));
	}

	@Test
	void updateEmployee_setsIdAndSaves() {
		Employee e = new Employee();
		when(employeeRepository.save(e)).thenReturn(e);

		Employee result = employeeController.updateEmployee(5L, e);
		assertEquals(5L, result.getId());
	}

	@Test
	void deleteEmployee_callsRepository() {
		employeeController.deleteEmployee(1L);
		verify(employeeRepository).deleteById(1L);
	}
}
