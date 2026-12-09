package com.sagarstack.services;

import java.math.BigDecimal;
import java.util.List;

import com.sagarstack.dtos.CourseRequestDTO;
import com.sagarstack.entities.Course;

public interface ICourseService {

	Course createCourse(CourseRequestDTO request);

	List<Course> getAllCourses();

	Course getCourseById(Long id);

	Course updateCourse(Long id, CourseRequestDTO request);

	void deleteCourse(Long id);

	List<Course> getCoursesWithinBudget(BigDecimal maxPrice);
}
