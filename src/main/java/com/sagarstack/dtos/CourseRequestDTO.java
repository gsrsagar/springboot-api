package com.sagarstack.dtos;

import java.math.BigDecimal;

public record CourseRequestDTO(
		String courseName,
		BigDecimal price,
		String duration) {
}
