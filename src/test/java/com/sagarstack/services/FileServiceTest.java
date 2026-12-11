package com.sagarstack.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import com.sagarstack.entities.FileEntity;
import com.sagarstack.repositories.FileRepository;

@ExtendWith(MockitoExtension.class)
class FileServiceTest {

	@Mock
	private FileRepository fileRepository;

	@InjectMocks
	private FileService fileService;

	@Test
	void saveFile_savesEntity() throws IOException {
		MultipartFile file = mock(MultipartFile.class);
		when(file.getOriginalFilename()).thenReturn("doc.pdf");
		when(file.getContentType()).thenReturn("application/pdf");
		when(file.getBytes()).thenReturn(new byte[] { 1, 2, 3 });
		when(fileRepository.save(any(FileEntity.class))).thenAnswer(inv -> inv.getArgument(0));

		FileEntity saved = fileService.saveFile(file);
		assertEquals("doc.pdf", saved.getFielName());
		assertEquals("application/pdf", saved.getFileType());
		assertEquals(3, saved.getData().length);
	}

	@Test
	void getFile_returnsOptional() {
		FileEntity entity = new FileEntity();
		when(fileRepository.findById(1L)).thenReturn(Optional.of(entity));
		assertTrue(fileService.getFile(1L).isPresent());
	}
}
