package com.smartzone.service;

import com.smartzone.exception.ValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Saves product photos uploaded in the admin panel into the folder smartzone.upload-dir (default ./uploads).
 * WebConfig serves that folder at /uploads/**. Only PNG, JPEG and WEBP up to 5 MB are accepted, and the file
 * gets a new random name, so a user-supplied name can never point outside the folder.
 */
@Service
public class ImageStorageService {
    private static final Map<String, String> TYPES = Map.of(
            "image/png", ".png", "image/jpeg", ".jpg", "image/webp", ".webp");
    private static final long MAX_BYTES = 5L * 1024 * 1024;

    private final Path root;

    public ImageStorageService(@Value("${smartzone.upload-dir:uploads}") String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public Path getRoot() { return root; }

    /** Returns the URL to store in products.image, e.g. "/uploads/products/3f2a....png". */
    public String saveProductImage(MultipartFile file) {
        String type = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        String extension = TYPES.get(type);
        if (extension == null) {
            throw new ValidationException(Map.of("image", "error.image.type"));
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ValidationException(Map.of("image", "error.image.size"));
        }
        try {
            Path folder = root.resolve("products");
            Files.createDirectories(folder);
            String name = UUID.randomUUID() + extension;
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, folder.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
            return "/uploads/products/" + name;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the image", e);
        }
    }
}
