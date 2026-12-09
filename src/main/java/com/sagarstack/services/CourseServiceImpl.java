package com.sagarstack.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.sagarstack.dtos.CourseRequestDTO;
import com.sagarstack.entities.Course;
import com.sagarstack.repositories.CourseRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class CourseServiceImpl implements ICourseService {

	private final CourseRepository courseRepository;

	public CourseServiceImpl(CourseRepository courseRepository) {
		this.courseRepository = courseRepository;
	}

	@Override
	public Course createCourse(CourseRequestDTO request) {
		Course course = new Course();
		course.setCourseName(request.courseName());
		course.setPrice(request.price());
		course.setDuration(request.duration());
		return courseRepository.save(course);
	}

	@Override
	public List<Course> getAllCourses() {
		return courseRepository.findAll();
	}

	@Override
	public Course getCourseById(Long id) {
		return courseRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found with id: " + id));
	}

	@Override
	public Course updateCourse(Long id, CourseRequestDTO request) {
		Course course = getCourseById(id);
		if (request.courseName() != null) {
			course.setCourseName(request.courseName());
		}
		if (request.price() != null) {
			course.setPrice(request.price());
		}
		if (request.duration() != null) {
			course.setDuration(request.duration());
		}
		return courseRepository.save(course);
	}

	@Override
	public void deleteCourse(Long id) {
		Course course = getCourseById(id);
		courseRepository.delete(course);
	}

	@Override
	public List<Course> getCoursesWithinBudget(BigDecimal maxPrice) {
		return courseRepository.findCoursesWithinBudget(maxPrice);
	}
}
