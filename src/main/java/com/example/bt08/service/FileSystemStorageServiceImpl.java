package com.example.bt08.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.apache.commons.io.FilenameUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.example.bt08.config.StorageProperties;
import com.example.bt08.exception.StorageException;
import com.example.bt08.exception.StorageFileNotFoundException;

@Service
public class FileSystemStorageServiceImpl implements IStorageService {

	private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
	private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "bmp");

	private final Path rootLocation;

	public FileSystemStorageServiceImpl(StorageProperties properties) {
		this.rootLocation = properties.getLocation().toAbsolutePath().normalize();
	}

	@Override
	public void init() {
		try {
			Files.createDirectories(rootLocation);
		} catch (IOException exception) {
			throw new StorageException("Không thể khởi tạo thư mục lưu trữ: " + rootLocation, exception);
		}
	}

	@Override
	public String store(MultipartFile file) {
		validateImage(file);
		String filename = getStorageFilename(file);
		Path destination = resolveInsideStorage(filename);
		try (InputStream input = file.getInputStream()) {
			Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
			return filename;
		} catch (IOException exception) {
			throw new StorageException("Không thể lưu file ảnh.", exception);
		}
	}

	@Override
	public Path load(String filename) {
		return resolveInsideStorage(filename);
	}

	@Override
	public Resource loadAsResource(String filename) {
		Path file = load(filename);
		try {
			Resource resource = new UrlResource(file.toUri());
			if (resource.exists() && resource.isReadable()) {
				return resource;
			}
			throw new StorageFileNotFoundException("Không tìm thấy hoặc không thể đọc file: " + filename);
		} catch (IOException exception) {
			throw new StorageFileNotFoundException("Không thể đọc file: " + filename, exception);
		}
	}

	@Override
	public void delete(String filename) {
		if (!StringUtils.hasText(filename)) {
			return;
		}
		try {
			Files.deleteIfExists(resolveInsideStorage(filename));
		} catch (IOException exception) {
			throw new StorageException("Không thể xóa file: " + filename, exception);
		}
	}

	@Override
	public String getStorageFilename(MultipartFile file) {
		if (file == null) {
			throw new IllegalArgumentException("File ảnh không được để trống.");
		}
		String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() == null
				? "" : file.getOriginalFilename());
		String extension = FilenameUtils.getExtension(originalFilename).toLowerCase(Locale.ROOT);
		if (!ALLOWED_EXTENSIONS.contains(extension)) {
			throw new IllegalArgumentException("Chỉ chấp nhận ảnh JPG, JPEG, PNG, GIF hoặc BMP.");
		}
		return UUID.randomUUID() + "." + extension;
	}

	private void validateImage(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("File ảnh không được để trống.");
		}
		if (file.getSize() > MAX_FILE_SIZE) {
			throw new IllegalArgumentException("Dung lượng ảnh tối đa là 5MB.");
		}
		getStorageFilename(file);
		try (InputStream input = file.getInputStream()) {
			if (ImageIO.read(input) == null) {
				throw new IllegalArgumentException("Nội dung file không phải ảnh hợp lệ.");
			}
		} catch (IOException exception) {
			throw new StorageException("Không thể kiểm tra file ảnh.", exception);
		}
	}

	private Path resolveInsideStorage(String filename) {
		if (!StringUtils.hasText(filename)) {
			throw new IllegalArgumentException("Tên file không được để trống.");
		}
		Path resolved = rootLocation.resolve(filename).normalize();
		if (!resolved.startsWith(rootLocation) || Path.of(filename).isAbsolute()) {
			throw new IllegalArgumentException("Đường dẫn file không hợp lệ.");
		}
		return resolved;
	}
}
