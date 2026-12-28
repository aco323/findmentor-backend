
package com.example.findmentor.backend.ad;

import com.example.findmentor.backend.ad.dto.AdImageResponse;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.user.User;

import com.example.findmentor.backend.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AdImageService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final int MAX_IMAGES_PER_AD = 10;

    private final AdImageRepository adImageRepository;
    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final Path uploadDirectory;

    public AdImageService(
            AdImageRepository adImageRepository,
            AdRepository adRepository,
            UserRepository userRepository,
            @Value("${app.upload.dir}") String uploadDirectory
    ) {
        this.adImageRepository = adImageRepository;
        this.adRepository = adRepository;
        this.userRepository = userRepository;
        this.uploadDirectory = Paths.get(uploadDirectory)
                .toAbsolutePath()
                .normalize();
    }

    @Transactional
    public List<AdImageResponse> uploadImages(Long adId, List<MultipartFile> files) {

        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new ResourceNotFoundException("Ad not found"));

        User currentUser = getCurrentUser();

        checkOwnership(ad, currentUser);

        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("At least one image is required");
        }

        long existingImages = adImageRepository.countByAd_Id(adId);

        if (existingImages + files.size() > MAX_IMAGES_PER_AD) {
            throw new IllegalArgumentException("An ad can have a maximum of 10 images");
        }

        List<AdImageResponse> responses = new ArrayList<>();
        List<Path> savedFiles = new ArrayList<>();

        try {
            Files.createDirectories(uploadDirectory);

            for (MultipartFile file : files) {

                validateImage(file);

                String originalFileName = file.getOriginalFilename() == null
                        ? "image"
                        : Paths.get(file.getOriginalFilename())
                        .getFileName()
                        .toString();
                if (originalFileName.length() > 255) {
                    originalFileName = originalFileName.substring(0, 255);
                }

                String extension = getExtension(file.getContentType());
                String storedFileName = UUID.randomUUID() + extension;

                Path destination = uploadDirectory.resolve(storedFileName)
                        .normalize();

                if (!destination.startsWith(uploadDirectory)) {
                    throw new IllegalArgumentException("Invalid file path");
                }

                try (var inputStream = file.getInputStream()) {
                    Files.copy(inputStream, destination);
                }
                savedFiles.add(destination);

                AdImage image = new AdImage();
                image.setFileName(storedFileName);
                image.setOriginalFileName(originalFileName);
                image.setContentType(file.getContentType());
                image.setFileSize(file.getSize());
                image.setFilePath(destination.toString());
                image.setCreatedAt(LocalDateTime.now());
                image.setAd(ad);

                AdImage savedImage = adImageRepository.save(image);

                responses.add(mapToResponse(savedImage));
            }

            return responses;

        } catch (IOException e) {
            deleteFiles(savedFiles);
            throw new IllegalStateException("Could not store uploaded images", e);
        } catch (RuntimeException e) {
            deleteFiles(savedFiles);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public List<AdImageResponse> getImages(Long adId) {

        if (!adRepository.existsById(adId)) {
            throw new ResourceNotFoundException("Ad not found");
        }

        return adImageRepository.findByAd_IdOrderByCreatedAtDesc(adId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void checkOwnership(Ad ad, User user) {

        boolean isOwner = ad.getUser().getId().equals(user.getId());

        boolean isAdmin = user.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ROLE_ADMIN"));

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You are not allowed to manage images for this ad");
        }
    }


    private void validateImage(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image cannot be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Image cannot be larger than 5 MB");
        }

        String contentType = file.getContentType();

        if (contentType == null) {
            throw new IllegalArgumentException("Unknown image type");
        }

        byte[] header;

        try (var inputStream = file.getInputStream()) {
            header = inputStream.readNBytes(12);
        }

        String detectedType = null;

        // JPEG signature
        if (header.length >= 3 &&
                (header[0] & 0xFF) == 0xFF &&
                (header[1] & 0xFF) == 0xD8 &&
                (header[2] & 0xFF) == 0xFF) {

            detectedType = "image/jpeg";
        }

        // PNG signature
        else if (header.length >= 8 &&
                (header[0] & 0xFF) == 0x89 &&
                header[1] == 0x50 &&
                header[2] == 0x4E &&
                header[3] == 0x47 &&
                header[4] == 0x0D &&
                header[5] == 0x0A &&
                header[6] == 0x1A &&
                header[7] == 0x0A) {

            detectedType = "image/png";
        }

        // WebP signature
        else if (header.length >= 12 &&
                header[0] == 'R' &&
                header[1] == 'I' &&
                header[2] == 'F' &&
                header[3] == 'F' &&
                header[8] == 'W' &&
                header[9] == 'E' &&
                header[10] == 'B' &&
                header[11] == 'P') {

            detectedType = "image/webp";
        }

        if (detectedType == null || !detectedType.equals(contentType)) {
            throw new IllegalArgumentException(
                    "Invalid image format. Only valid JPEG, PNG and WebP images are allowed"
            );
        }
    }


    private String getExtension(String contentType) {

        return switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new IllegalArgumentException("Unsupported image type");
        };
    }

    private AdImageResponse mapToResponse(AdImage image) {

        return new AdImageResponse(
                image.getId(),
                image.getOriginalFileName(),
                image.getContentType(),
                image.getFileSize(),
                "/api/images/" + image.getId(),
                image.getCreatedAt()
        );
    }

    private void deleteFiles(List<Path> paths) {

        for (Path path : paths) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException ignored) {
                // Cleanup is best-effort.
            }
        }
    }

    @Transactional(readOnly = true)
    public AdImage getImageById(Long imageId) {
        return adImageRepository.findById(imageId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Image not found"));
    }

    @Transactional
    public void deleteImage(Long imageId) {

        AdImage image = adImageRepository.findById(imageId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Image not found"));

        User currentUser = getCurrentUser();

        checkOwnership(image.getAd(), currentUser);

        Path imagePath = Paths.get(image.getFilePath())
                .toAbsolutePath()
                .normalize();

        if (!imagePath.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid image path");
        }

        try {
            Files.deleteIfExists(imagePath);
        } catch (IOException e) {
            throw new IllegalStateException("Could not delete image file", e);
        }

        adImageRepository.delete(image);
    }
    public void deleteImageFilesAfterAdDeletion(Long adId) {
        List<Path> imagePaths = adImageRepository
                .findByAd_IdOrderByCreatedAtDesc(adId)
                .stream()
                .map(image -> Path.of(image.getFilePath()).toAbsolutePath().normalize())
                .filter(path -> path.startsWith(uploadDirectory))
                .toList();

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            deleteFiles(imagePaths);
                        }
                    }
            );
        } else {
            deleteFiles(imagePaths);
        }
    }


}
