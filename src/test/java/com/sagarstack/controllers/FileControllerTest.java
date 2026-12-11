package com.sagarstack.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.sagarstack.entities.FileEntity;
import com.sagarstack.services.FileService;

@ExtendWith(MockitoExtension.class)
class FileControllerTest {

	@Mock
	private FileService service;

	@InjectMocks
	private FileController fileController;

	@Test
	void uploadFile_success() throws IOException {
		MultipartFile file = mock(MultipartFile.class);
		FileEntity saved = new FileEntity();
		saved.setId(10L);
		when(service.saveFile(file)).thenReturn(saved);

		ResponseEntity<String> resp = fileController.uploadFile(file);
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals("File uploaded successfully withID: 10", resp.getBody());
	}

	@Test
	void uploadFile_ioException_returns500() throws IOException {
		MultipartFile file = mock(MultipartFile.class);
		when(service.saveFile(file)).thenThrow(new IOException("disk error"));

		ResponseEntity<String> resp = fileController.uploadFile(file);
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
		assertEquals("Failed toupload file", resp.getBody());
	}

	@Test
	void downloadFile_notFound_returns404() {
		when(service.getFile(1L)).thenReturn(Optional.empty());

		ResponseEntity<ByteArrayResource> resp = fileController.downloadFile(1L);
		assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
		assertNull(resp.getBody());
	}

	@Test
	void downloadFile_found_returnsOkWithBytes() {
		FileEntity entity = new FileEntity();
		entity.setId(1L);
		entity.setFielName("test.txt");
		entity.setFileType("text/plain");
		entity.setData("hello".getBytes());
		when(service.getFile(1L)).thenReturn(Optional.of(entity));

		ResponseEntity<ByteArrayResource> resp = fileController.downloadFile(1L);
		assertEquals(HttpStatus.OK, resp.getStatusCode());
		assertEquals(5, resp.getBody().contentLength());
	}
}
