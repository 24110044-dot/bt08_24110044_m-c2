package com.example.bt08.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import com.example.bt08.config.StorageProperties;

class FileSystemStorageServiceImplTest {

	@TempDir
	Path tempDirectory;

	private FileSystemStorageServiceImpl storageService;

	@BeforeEach
	void setUp() {
		StorageProperties properties = new StorageProperties();
		properties.setLocation(tempDirectory);
		storageService = new FileSystemStorageServiceImpl(properties);
		storageService.init();
	}

	@Test
	void storeCreatesUniqueImageAndDeleteRemovesIt() throws IOException {
		byte[] image = pngImage();
		MockMultipartFile upload = new MockMultipartFile("icon", "icon.png", "image/png", image);

		String first = storageService.store(upload);
		String second = storageService.store(upload);

		assertNotEquals(first, second);
		assertTrue(first.matches("[0-9a-f-]{36}\\.png"));
		assertTrue(storageService.loadAsResource(first).isReadable());
		storageService.delete(first);
		assertFalse(Files.exists(storageService.load(first)));
	}

	@Test
	void rejectsTraversalAndNonImageContent() {
		assertThrows(IllegalArgumentException.class, () -> storageService.load("..\\outside.png"));
		MockMultipartFile invalid = new MockMultipartFile("icon", "fake.png", "image/png", new byte[] {1, 2, 3});

		assertThrows(IllegalArgumentException.class, () -> storageService.store(invalid));
	}

	private byte[] pngImage() throws IOException {
		BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		ImageIO.write(image, "png", output);
		return output.toByteArray();
	}
}
