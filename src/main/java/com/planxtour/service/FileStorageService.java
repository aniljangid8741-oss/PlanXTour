package com.planxtour.service;

import com.planxtour.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> PHOTO_EXTS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> DOC_EXTS = Set.of("jpg", "jpeg", "png", "pdf");

    private final Path profileDir;
    private final Path identityDir;

    public FileStorageService(
        @Value("${planxtour.upload.profile-dir:./uploads/profiles}") String profileDir,
        @Value("${planxtour.upload.identity-dir:./uploads/identity}") String identityDir
    ) throws IOException {
        this.profileDir = Paths.get(profileDir).toAbsolutePath().normalize();
        this.identityDir = Paths.get(identityDir).toAbsolutePath().normalize();
        Files.createDirectories(this.profileDir);
        Files.createDirectories(this.identityDir);
    }

    public String storeProfilePhoto(MultipartFile file) {
        String ext = validateAndGetExtension(file, PHOTO_EXTS, "Only JPG, JPEG, PNG, or WEBP profile photos are allowed.");
        String filename = UUID.randomUUID() + "." + ext;
        saveFile(file, profileDir.resolve(filename));
        return "/uploads/profiles/" + filename;
    }

    /**
     * Identity documents are saved outside static web resources with randomized UUID filenames.
     * Access is strictly enforced by authenticated controller endpoint (owner guide or ADMIN only).
     */
    public String storeIdentityDocument(MultipartFile file) {
        String ext = validateAndGetExtension(file, DOC_EXTS, "Only JPG, JPEG, PNG, or PDF identity documents are allowed.");
        String filename = "id_" + UUID.randomUUID() + "." + ext;
        saveFile(file, identityDir.resolve(filename));
        return filename;
    }

    public Path resolveIdentityDocument(String filename) {
        if (filename == null || filename.isBlank() || filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            throw new BadRequestException("Invalid identity document reference.");
        }
        Path target = identityDir.resolve(filename).normalize();
        if (!target.startsWith(identityDir)) {
            throw new BadRequestException("Invalid document path.");
        }
        return target;
    }

    private String validateAndGetExtension(MultipartFile file, Set<String> allowed, String errMsg) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a non-empty file to upload.");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BadRequestException("File size must not exceed 5 MB.");
        }
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        int idx = original.lastIndexOf('.');
        String ext = idx >= 0 ? original.substring(idx + 1).toLowerCase() : "";
        if (!allowed.contains(ext)) {
            throw new BadRequestException(errMsg);
        }
        return ext;
    }

    private void saveFile(MultipartFile file, Path target) {
        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BadRequestException("Failed to store uploaded file.");
        }
    }

    public static String maskIdNumber(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String clean = raw.replaceAll("\\s+", "");
        if (clean.length() <= 4) return "****";
        return "*".repeat(Math.max(4, clean.length() - 4)) + clean.substring(clean.length() - 4);
    }
}
