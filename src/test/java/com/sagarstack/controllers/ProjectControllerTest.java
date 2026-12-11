package com.sagarstack.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.sagarstack.dtos.CourseResponseDTO;

class ProjectControllerTest {

	@Test
	void getCourses_returnsTwoProjects() {
		ProjectController controller = new ProjectController();
		List<CourseResponseDTO> result = controller.getCourses();
		assertEquals(2, result.size());
	}
}
