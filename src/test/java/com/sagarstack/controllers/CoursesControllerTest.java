package com.sagarstack.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.sagarstack.dtos.CourseRequestDTO;
import com.sagarstack.entities.Course;
import com.sagarstack.services.ICourseService;

@ExtendWith(MockitoExtension.class)
class CoursesControllerTest {

	@Mock
	private ICourseService courseService;

	@InjectMocks
	private CoursesController coursesController;

	@Test
	void createCourse_returnsCreated() {
		CourseRequestDTO req = new CourseRequestDTO("Java", BigDecimal.valueOf(500), "6 months");
		Course saved = new Course(1L, "Java", BigDecimal.valueOf(500), "6 months");
		when(courseService.createCourse(req)).thenReturn(saved);

		ResponseEntity<Course> resp = coursesController.createCourse(req);
		assertEquals(HttpStatus.CREATED, resp.getStatusCode());
		assertEquals(saved, resp.getBody());
	}

	@Test
	void getAllCourses_returnsList() {
		List<Course> list = List.of(new Course(1L, "Java", BigDecimal.TEN, "3m"));
		when(courseService.getAllCourses()).thenReturn(list);

		ResponseEntity<List<Course>> resp = coursesController.getAllCourses();
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals(1, resp.getBody().size());
	}

	@Test
	void getCourseById_returnsCourse() {
		Course c = new Course(1L, "Java", BigDecimal.TEN, "3m");
		when(courseService.getCourseById(1L)).thenReturn(c);

		ResponseEntity<Course> resp = coursesController.getCourseById(1L);
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals(c, resp.getBody());
	}

	@Test
	void getCoursesWithinBudget_returnsList() {
		List<Course> list = List.of(new Course(1L, "Java", BigDecimal.TEN, "3m"));
		when(courseService.getCoursesWithinBudget(BigDecimal.valueOf(100))).thenReturn(list);

		ResponseEntity<List<Course>> resp = coursesController.getCoursesWithinBudget(BigDecimal.valueOf(100));
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals(list, resp.getBody());
	}

	@Test
	void updateCourse_returnsUpdated() {
		CourseRequestDTO req = new CourseRequestDTO("Spring", BigDecimal.valueOf(200), "4m");
		Course updated = new Course(1L, "Spring", BigDecimal.valueOf(200), "4m");
		when(courseService.updateCourse(1L, req)).thenReturn(updated);

		ResponseEntity<Course> resp = coursesController.updateCourse(1L, req);
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals(updated, resp.getBody());
	}

	@Test
	void deleteCourse_returnsOk() {
		ResponseEntity<Map<String, String>> resp = coursesController.deleteCourse(1L);
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals("Course deleted successfully", resp.getBody().get("message"));
		verify(courseService).deleteCourse(1L);
	}
}
