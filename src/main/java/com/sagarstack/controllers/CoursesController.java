package com.sagarstack.controllers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sagarstack.dtos.CourseRequestDTO;
import com.sagarstack.entities.Course;
import com.sagarstack.services.ICourseService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/courses")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
public class CoursesController {

	private final ICourseService courseService;

	public CoursesController(ICourseService courseService) {
		this.courseService = courseService;
	}

	@PostMapping
	public ResponseEntity<Course> createCourse(@RequestBody CourseRequestDTO request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(courseService.createCourse(request));
	}

	@GetMapping
	public ResponseEntity<List<Course>> getAllCourses() {
		return ResponseEntity.ok(courseService.getAllCourses());
	}

	@GetMapping("/{id}")
	public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
		return ResponseEntity.ok(courseService.getCourseById(id));
	}

	@GetMapping("/budget")
	public ResponseEntity<List<Course>> getCoursesWithinBudget(@RequestParam BigDecimal maxPrice) {
		return ResponseEntity.ok(courseService.getCoursesWithinBudget(maxPrice));
	}

	@PutMapping("/{id}")
	public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestBody CourseRequestDTO request) {
		return ResponseEntity.ok(courseService.updateCourse(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Map<String, String>> deleteCourse(@PathVariable Long id) {
		courseService.deleteCourse(id);
		return ResponseEntity.ok(Map.of("message", "Course deleted successfully"));
	}
}
