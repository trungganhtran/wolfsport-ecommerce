package com.wolfsport.wolfsport.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private static final long MAX_SIZE = 5L * 1024 * 1024; // 5MB
    private static final String PREFIX = "sp-"; // đánh dấu ảnh do admin tải lên
    private static final Map<String, String> TYPES = Map.of(
            "image/jpeg", ".jpg", "image/png", ".png",
            "image/webp", ".webp", "image/gif", ".gif");

    private final Path root;

    public FileStorageService(
            @Value("${app.upload-dir:src/main/resources/static/images}") String uploadDir) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new IllegalStateException("Không tạo được thư mục " + root, e);
        }
    }

    public Path getRoot() {
        return root;
    }

    /** Lưu ảnh, trả về đường dẫn ghi vào cột image_url (vd: images/sp-ab12.jpg). Không chọn ảnh thì trả về null. */
    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String type = file.getContentType() == null ? null : file.getContentType().toLowerCase();
        String ext = type == null ? null : TYPES.get(type);
        if (ext == null) {
            throw new IllegalArgumentException("Chỉ chấp nhận ảnh JPG, PNG, WEBP hoặc GIF");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException("Ảnh không được vượt quá 5MB");
        }
        try {
            String name = PREFIX + UUID.randomUUID() + ext;
            Files.copy(file.getInputStream(), root.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            return "images/" + name;
        } catch (IOException e) {
            throw new IllegalStateException("Không thể lưu ảnh", e);
        }
    }

    /** Chỉ xóa ảnh do admin tải lên (tên bắt đầu bằng sp-), không đụng tới ảnh có sẵn của project. */
    public void deleteIfUploaded(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith("images/" + PREFIX)) {
            return;
        }
        Path file = root.resolve(imageUrl.substring("images/".length())).normalize();
        if (!file.startsWith(root)) {
            return;
        }
        try {
            Files.deleteIfExists(file);
        } catch (IOException ignored) {
            // không xóa được thì bỏ qua
        }
    }
}