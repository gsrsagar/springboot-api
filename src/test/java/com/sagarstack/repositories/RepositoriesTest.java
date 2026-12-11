package com.sagarstack.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;

import com.sagarstack.APi_Project.APiProjectApplication;
import com.sagarstack.entities.Course;
import com.sagarstack.entities.Employee;
import com.sagarstack.entities.FileEntity;
import com.sagarstack.entities.Role;
import com.sagarstack.entities.User;

@DataJpaTest
@ContextConfiguration(classes = APiProjectApplication.class)
class RepositoriesTest {

	@Autowired
	private CourseRepository courseRepository;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private FileRepository fileRepository;

	@Autowired
	private UserRepository userRepository;

	@Test
	void courseRepository_queriesWork() {
		courseRepository.save(new Course(null, "Java", BigDecimal.valueOf(300), "6m"));
		courseRepository.save(new Course(null, "Spring Boot", BigDecimal.valueOf(800), "4m"));

		assertTrue(courseRepository.findByCourseNameIgnoreCase("java").isPresent());
		List<Course> affordable = courseRepository.findCoursesWithinBudget(BigDecimal.valueOf(500));
		assertEquals(1, affordable.size());
		assertEquals("Java", affordable.get(0).getCourseName());
	}

	@Test
	void employeeRepository_findByNameWorks() {
		Employee emp = new Employee();
		emp.setName("Alice");
		emp.setAddress("NYC");
		employeeRepository.save(emp);

		List<Employee> found = employeeRepository.findByName("Alice");
		assertEquals(1, found.size());
	}

	@Test
	void fileRepository_saveAndFindWorks() {
		FileEntity file = new FileEntity();
		file.setFielName("notes.txt");
		file.setFileType("text/plain");
		file.setData("hello".getBytes());
		FileEntity saved = fileRepository.save(file);

		assertTrue(fileRepository.findById(saved.getId()).isPresent());
	}

	@Test
	void userRepository_findByEmailWorks() {
		User user = new User("Sagar", "sagar@example.com");
		user.setPasswordHash("hash");
		user.setPasswordSalt("salt");
		user.setRole(Role.ADMIN);
		userRepository.save(user);

		assertTrue(userRepository.findByEmail("sagar@example.com").isPresent());
	}
}
