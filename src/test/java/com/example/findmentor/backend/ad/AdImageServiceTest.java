
package com.example.findmentor.backend.ad;

import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AdImageServiceTest {

    @TempDir
    Path tempDir;

    private AdImageRepository adImageRepository;
    private AdRepository adRepository;
    private UserRepository userRepository;

    private AdImageService adImageService;

    private User owner;
    private User anotherUser;
    private Ad ad;

    @BeforeEach
    void setUp() {
        adImageRepository = mock(AdImageRepository.class);
        adRepository = mock(AdRepository.class);
        userRepository = mock(UserRepository.class);

        adImageService = new AdImageService(
                adImageRepository,
                adRepository,
                userRepository,
                tempDir.resolve("uploads").toString()
        );

        owner = mock(User.class);
        anotherUser = mock(User.class);
        ad = mock(Ad.class);

        when(owner.getId()).thenReturn(1L);
        when(owner.getRoles()).thenReturn(Set.of());

        when(anotherUser.getId()).thenReturn(2L);
        when(anotherUser.getRoles()).thenReturn(Set.of());

        when(ad.getUser()).thenReturn(owner);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(String email, User user) {
        var authentication =
                new UsernamePasswordAuthenticationToken(email, "password");

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        when(userRepository.findByEmailIgnoreCase(email))
                .thenReturn(Optional.of(user));
    }

    private MockMultipartFile validPng() {
        byte[] pngHeader = {
                (byte) 0x89, 0x50, 0x4E, 0x47,
                0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x00
        };

        return new MockMultipartFile(
                "files",
                "test.png",
                "image/png",
                pngHeader
        );
    }

    @Test
    void uploadImagesShouldSaveImageWhenUserIsOwner() {
        authenticateAs("owner@example.com", owner);

        when(adRepository.findById(1L))
                .thenReturn(Optional.of(ad));

        when(adImageRepository.countByAd_Id(1L))
                .thenReturn(0L);

        when(adImageRepository.save(any(AdImage.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = adImageService.uploadImages(
                1L,
                List.of(validPng())
        );

        assertEquals(1, result.size());

        verify(adImageRepository).save(any(AdImage.class));
    }

    @Test
    void uploadImagesShouldThrowWhenAdNotFound() {
        when(adRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> adImageService.uploadImages(
                        1L,
                        List.of(validPng())
                )
        );

        verify(adImageRepository, never())
                .save(any(AdImage.class));
    }

    @Test
    void uploadImagesShouldThrowWhenUserIsNotOwner() {
        authenticateAs("other@example.com", anotherUser);

        when(adRepository.findById(1L))
                .thenReturn(Optional.of(ad));

        assertThrows(
                AccessDeniedException.class,
                () -> adImageService.uploadImages(
                        1L,
                        List.of(validPng())
                )
        );

        verify(adImageRepository, never())
                .save(any(AdImage.class));
    }

    @Test
    void uploadImagesShouldThrowWhenFilesAreEmpty() {
        authenticateAs("owner@example.com", owner);

        when(adRepository.findById(1L))
                .thenReturn(Optional.of(ad));

        assertThrows(
                IllegalArgumentException.class,
                () -> adImageService.uploadImages(1L, List.of())
        );
    }

    @Test
    void uploadImagesShouldThrowWhenFilesAreNull() {
        authenticateAs("owner@example.com", owner);

        when(adRepository.findById(1L))
                .thenReturn(Optional.of(ad));

        assertThrows(
                IllegalArgumentException.class,
                () -> adImageService.uploadImages(1L, null)
        );
    }

    @Test
    void uploadImagesShouldThrowWhenMaximumImageCountIsExceeded() {
        authenticateAs("owner@example.com", owner);

        when(adRepository.findById(1L))
                .thenReturn(Optional.of(ad));

        when(adImageRepository.countByAd_Id(1L))
                .thenReturn(9L);

        assertThrows(
                IllegalArgumentException.class,
                () -> adImageService.uploadImages(
                        1L,
                        List.of(validPng(), validPng())
                )
        );

        verify(adImageRepository, never())
                .save(any(AdImage.class));
    }

    @Test
    void uploadImagesShouldThrowWhenImageIsEmpty() {
        authenticateAs("owner@example.com", owner);

        when(adRepository.findById(1L))
                .thenReturn(Optional.of(ad));

        when(adImageRepository.countByAd_Id(1L))
                .thenReturn(0L);

        MockMultipartFile emptyFile = new MockMultipartFile(
                "files",
                "empty.png",
                "image/png",
                new byte[0]
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> adImageService.uploadImages(
                        1L,
                        List.of(emptyFile)
                )
        );
    }

    @Test
    void uploadImagesShouldThrowWhenContentTypeIsNull() {
        authenticateAs("owner@example.com", owner);

        when(adRepository.findById(1L))
                .thenReturn(Optional.of(ad));

        when(adImageRepository.countByAd_Id(1L))
                .thenReturn(0L);

        MockMultipartFile file = new MockMultipartFile(
                "files",
                "test.png",
                null,
                new byte[]{1, 2, 3}
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> adImageService.uploadImages(1L, List.of(file))
        );
    }

    @Test
    void uploadImagesShouldThrowWhenImageFormatIsInvalid() {
        authenticateAs("owner@example.com", owner);

        when(adRepository.findById(1L))
                .thenReturn(Optional.of(ad));

        when(adImageRepository.countByAd_Id(1L))
                .thenReturn(0L);

        MockMultipartFile invalidFile = new MockMultipartFile(
                "files",
                "test.png",
                "image/png",
                new byte[]{1, 2, 3, 4, 5, 6}
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> adImageService.uploadImages(
                        1L,
                        List.of(invalidFile)
                )
        );
    }

    @Test
    void getImagesShouldThrowWhenAdNotFound() {
        when(adRepository.existsById(1L))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> adImageService.getImages(1L)
        );
    }

    @Test
    void getImagesShouldReturnImages() {
        when(adRepository.existsById(1L))
                .thenReturn(true);

        when(adImageRepository.findByAd_IdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of());

        var result = adImageService.getImages(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getImageByIdShouldThrowWhenImageNotFound() {
        when(adImageRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> adImageService.getImageById(1L)
        );
    }

    @Test
    void getImageByIdShouldReturnImage() {
        AdImage image = mock(AdImage.class);

        when(adImageRepository.findById(1L))
                .thenReturn(Optional.of(image));

        assertSame(image, adImageService.getImageById(1L));
    }

    @Test
    void deleteImageShouldThrowWhenImageNotFound() {
        when(adImageRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> adImageService.deleteImage(1L)
        );
    }

    @Test
    void deleteImageShouldDeleteImageWhenUserIsOwner() throws IOException {
        authenticateAs("owner@example.com", owner);

        Path uploadDirectory = tempDir.resolve("uploads");
        Files.createDirectories(uploadDirectory);

        Path imagePath = uploadDirectory.resolve("test.png");
        Files.write(imagePath, new byte[]{1, 2, 3});

        AdImage image = mock(AdImage.class);

        when(image.getAd()).thenReturn(ad);
        when(image.getFilePath()).thenReturn(imagePath.toString());

        when(adImageRepository.findById(1L))
                .thenReturn(Optional.of(image));

        adImageService.deleteImage(1L);

        assertFalse(Files.exists(imagePath));

        verify(adImageRepository).delete(image);
    }

    @Test
    void deleteImageShouldThrowWhenUserIsNotOwner() {
        authenticateAs("other@example.com", anotherUser);

        AdImage image = mock(AdImage.class);

        when(image.getAd()).thenReturn(ad);

        when(adImageRepository.findById(1L))
                .thenReturn(Optional.of(image));

        assertThrows(
                AccessDeniedException.class,
                () -> adImageService.deleteImage(1L)
        );

        verify(adImageRepository, never()).delete(any());
    }
}
