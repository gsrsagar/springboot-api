package com.sagarstack.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HomeControllerTest {

	@Test
	void redirectToSwagger_returnsRedirect() {
		HomeController controller = new HomeController();
		assertEquals("redirect:/swagger-ui/index.html", controller.redirectToSwagger());
	}
}
