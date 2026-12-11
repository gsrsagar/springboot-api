package com.sagarstack.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

class EntitiesCoverageTest {

	@Test
	void user_constructorsAndGettersSetters() {
		User u1 = new User(1L, "Name", "e@t.com", "Addr");
		assertEquals(1L, u1.getId());
		assertEquals("Name", u1.getName());
		assertEquals("e@t.com", u1.getEmail());
		assertEquals("Addr", u1.getAddress());

		u1.setId(2L);
		u1.setName("N2");
		u1.setEmail("e2@t.com");
		u1.setAddress("A2");
		u1.setPasswordHash("h");
		u1.setPasswordSalt("s");
		u1.setRole(Role.ADMIN);
		assertEquals("h", u1.getPasswordHash());
		assertEquals("s", u1.getPasswordSalt());
		assertEquals(Role.ADMIN, u1.getRole());
	}

	@Test
	void course_constructorsAndGettersSetters() {
		Course c = new Course(1L, "Java", BigDecimal.TEN, "6m");
		c.setId(2L);
		c.setCourseName("Spring");
		c.setPrice(BigDecimal.ONE);
		c.setDuration("3m");
		assertEquals(2L, c.getId());
		assertEquals("Spring", c.getCourseName());
		assertEquals(BigDecimal.ONE, c.getPrice());
		assertEquals("3m", c.getDuration());
	}

	@Test
	void employee_and_department_and_fileEntity() {
		Department d = new Department();
		assertNotNull(d);

		Employee e = new Employee();
		e.setId(1L);
		e.setName("Emp");
		e.setAddress("Addr");
		e.setDepartments(List.of(d));
		assertEquals(1L, e.getId());
		assertEquals("Emp", e.getName());
		assertEquals("Addr", e.getAddress());
		assertEquals(1, e.getDepartments().size());

		FileEntity f = new FileEntity();
		f.setId(1L);
		f.setFielName("a.txt");
		f.setFileType("text/plain");
		f.setData(new byte[] { 1 });
		assertEquals(1L, f.getId());
		assertEquals("a.txt", f.getFielName());
		assertEquals("text/plain", f.getFileType());
		assertEquals(1, f.getData().length);

		FileEntity f2 = new FileEntity(2L, "b.txt", "text/plain", new byte[] { 2 });
		assertEquals(2L, f2.getId());
	}

	@Test
	void student_and_userProfile() {
		Student s = new Student();
		assertNotNull(s);
		UserProfile p = new UserProfile();
		assertNotNull(p);
	}
}
