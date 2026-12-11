package com.sagarstack.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.sagarstack.dtos.AuthDtos.AuthResponse;
import com.sagarstack.dtos.AuthDtos.LoginRequest;
import com.sagarstack.dtos.AuthDtos.LogoutRequest;
import com.sagarstack.dtos.AuthDtos.RefreshTokenRequest;
import com.sagarstack.dtos.AuthDtos.RegisterRequest;
import com.sagarstack.entities.Role;
import com.sagarstack.entities.User;

class DtosCoverageTest {

	@Test
	void authDtos_recordsAndClass() {
		AuthDtos dtos = new AuthDtos();
		assertNotNull(dtos);
		RegisterRequest reg = new RegisterRequest("n", "e", "a", "p", Role.USER);
		LoginRequest log = new LoginRequest("e", "p");
		RefreshTokenRequest ref = new RefreshTokenRequest("r");
		LogoutRequest out = new LogoutRequest("r");
		AuthResponse resp = new AuthResponse("a", "r", "Bearer", "e", "USER");
		assertEquals("n", reg.name());
		assertEquals("e", log.email());
		assertEquals("r", ref.refreshToken());
		assertEquals("r", out.refreshToken());
		assertEquals("a", resp.accessToken());
	}

	@Test
	void courseDtos_and_userDtos() {
		CourseRequestDTO req = new CourseRequestDTO("Java", BigDecimal.TEN, "6m");
		assertEquals("Java", req.courseName());

		CourseResponseDTO cResp = new CourseResponseDTO("Java", "6m");
		cResp.setCourseName("Spring");
		cResp.setDuration("3m");
		assertEquals("Spring", cResp.getCourseName());
		assertEquals("3m", cResp.getDuration());

		UserRequestDTO uReq = new UserRequestDTO();
		uReq.setId(1);
		uReq.setName("Sagar");
		uReq.setEmail("s@test.com");
		uReq.setAddress("Addr");
		assertEquals(1, uReq.getId());
		assertEquals("Sagar", uReq.getName());

		UserResponse uResp1 = new UserResponse();
		uResp1.setUsers(List.of(new User()));
		uResp1.setStatus("OK");
		uResp1.setStatusCode(200);
		uResp1.setErrorMessage("none");
		assertEquals(1, uResp1.getUsers().size());
		assertEquals("OK", uResp1.getStatus());
		assertEquals(200, uResp1.getStatusCode());
		assertEquals("none", uResp1.getErrorMessage());

		UserResponse uResp2 = new UserResponse(List.of(), "ERR", 500, "fail");
		assertEquals(500, uResp2.getStatusCode());
	}
}
