package com.sagarstack.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.sagarstack.dtos.CourseRequestDTO;
import com.sagarstack.entities.Course;
import com.sagarstack.repositories.CourseRepository;

@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

	@Mock
	private CourseRepository courseRepository;

	@InjectMocks
	private CourseServiceImpl courseService;

	@Test
	void createCourse_savesAndReturns() {
		CourseRequestDTO req = new CourseRequestDTO("Java", BigDecimal.valueOf(500), "6m");
		when(courseRepository.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));

		Course created = courseService.createCourse(req);
		assertEquals("Java", created.getCourseName());
		assertEquals(BigDecimal.valueOf(500), created.getPrice());
		assertEquals("6m", created.getDuration());
	}

	@Test
	void getAllCourses_returnsList() {
		when(courseRepository.findAll()).thenReturn(List.of(new Course(1L, "Java", BigDecimal.TEN, "3m")));
		assertEquals(1, courseService.getAllCourses().size());
	}

	@Test
	void getCourseById_found() {
		Course c = new Course(1L, "Java", BigDecimal.TEN, "3m");
		when(courseRepository.findById(1L)).thenReturn(Optional.of(c));
		assertEquals(c, courseService.getCourseById(1L));
	}

	@Test
	void getCourseById_notFound_throws404() {
		when(courseRepository.findById(1L)).thenReturn(Optional.empty());
		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> courseService.getCourseById(1L));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void updateCourse_updatesNonNullFields() {
		Course existing = new Course(1L, "Java", BigDecimal.TEN, "3m");
		when(courseRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(courseRepository.save(existing)).thenReturn(existing);

		Course updated = courseService.updateCourse(1L, new CourseRequestDTO("Spring", BigDecimal.ONE, "2m"));
		assertEquals("Spring", updated.getCourseName());
		assertEquals(BigDecimal.ONE, updated.getPrice());
		assertEquals("2m", updated.getDuration());
	}

	@Test
	void updateCourse_ignoresNullFields() {
		Course existing = new Course(1L, "Java", BigDecimal.TEN, "3m");
		when(courseRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(courseRepository.save(existing)).thenReturn(existing);

		Course updated = courseService.updateCourse(1L, new CourseRequestDTO(null, null, null));
		assertEquals("Java", updated.getCourseName());
		assertEquals(BigDecimal.TEN, updated.getPrice());
		assertEquals("3m", updated.getDuration());
	}

	@Test
	void deleteCourse_deletesExisting() {
		Course existing = new Course(1L, "Java", BigDecimal.TEN, "3m");
		when(courseRepository.findById(1L)).thenReturn(Optional.of(existing));

		courseService.deleteCourse(1L);
		verify(courseRepository).delete(existing);
	}

	@Test
	void getCoursesWithinBudget_delegatesToRepo() {
		when(courseRepository.findCoursesWithinBudget(BigDecimal.valueOf(100)))
				.thenReturn(List.of(new Course(1L, "Java", BigDecimal.TEN, "3m")));
		assertEquals(1, courseService.getCoursesWithinBudget(BigDecimal.valueOf(100)).size());
	}
}
