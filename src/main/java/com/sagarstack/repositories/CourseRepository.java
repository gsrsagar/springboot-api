package com.sagarstack.repositories;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sagarstack.entities.Course;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

	Optional<Course> findByCourseNameIgnoreCase(String courseName);

	@Query("SELECT c FROM Course c WHERE c.price <= :maxPrice")
	List<Course> findCoursesWithinBudget(@Param("maxPrice") BigDecimal maxPrice);
}
