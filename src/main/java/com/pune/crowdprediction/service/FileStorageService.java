package com.pune.crowdprediction.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

@Service
public class FileStorageService {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024; // 5 MB
    private static final String LEGACY_URL_PREFIX = "/uploads/crowd-reports/";

    private static final Map<String, String> ALLOWED_CONTENT_TYPES = Map.of(
            "image/jpeg", "image/jpeg",
            "image/jpg", "image/jpeg",
            "image/png", "image/png",
            "image/webp", "image/webp"
    );

    private final Path uploadRoot;

    public FileStorageService(@Value("${app.upload.dir:uploads/crowd-reports}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public record ValidatedPhoto(byte[] data, String contentType) {
    }

    /**
     * Checks whether a legacy disk-based upload URL exists locally and returns its normalized public URL, or null.
     */
    public String resolveLegacyLocalPhotoUrl(String photoUrl) {
        if (photoUrl == null || photoUrl.isBlank()) {
            return null;
        }
        String normalized = photoUrl.startsWith("/") ? photoUrl : "/" + photoUrl;
        if (!normalized.startsWith(LEGACY_URL_PREFIX)) {
            return null;
        }
        String filename = normalized.substring(LEGACY_URL_PREFIX.length());
        if (filename.isEmpty() || filename.contains("/") || filename.contains("\\") || filename.contains("..")) {
            return null;
        }
        Path candidate = uploadRoot.resolve(filename).normalize();
        if (!candidate.startsWith(uploadRoot) || !Files.isRegularFile(candidate)) {
            return null;
        }
        return LEGACY_URL_PREFIX + filename;
    }

    /**
     * Validates an optional crowd report image and reads its bytes for database storage.
     */
    public ValidatedPhoto validateAndReadPhoto(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("Uploaded image exceeds the 5 MB size limit.");
        }

        String rawType = file.getContentType() != null ? file.getContentType().toLowerCase() : "";
        String normalizedType = ALLOWED_CONTENT_TYPES.get(rawType);
        if (normalizedType == null) {
            normalizedType = resolveContentTypeFromFilename(file.getOriginalFilename());
        }
        if (normalizedType == null) {
            throw new IllegalArgumentException("Only JPG, PNG, and WebP images are allowed.");
        }

        try {
            byte[] bytes = file.getBytes();
            if (bytes.length > MAX_FILE_SIZE_BYTES) {
                throw new IllegalArgumentException("Uploaded image exceeds the 5 MB size limit.");
            }
            return new ValidatedPhoto(bytes, normalizedType);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read uploaded photo. Please try again.", ex);
        }
    }

    private String resolveContentTypeFromFilename(String originalFilename) {
        if (originalFilename == null) {
            return null;
        }
        String lower = originalFilename.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        return null;
    }
}
