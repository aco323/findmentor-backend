
package com.example.findmentor.backend.user.service;

import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.dto.ChangePasswordRequest;
import com.example.findmentor.backend.user.dto.UpdateProfileRequest;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void getUserById_shouldReturnUser_whenUserExists() {
        User user = createUser(1L, "Marko", "Markovic");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        User result = userService.getUserById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Marko", result.getFirstName());
        assertEquals("Markovic", result.getLastName());

        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_shouldThrowException_whenUserDoesNotExist() {
        when(userRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(10L)
        );
    }

    @Test
    void getUserByEmail_shouldReturnUser_whenUserExists() {
        User user = createUser(1L, "Marko", "Markovic");

        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(user));

        User result = userService.getUserByEmail("marko@example.com");

        assertEquals(1L, result.getId());
        assertEquals("Marko", result.getFirstName());

        verify(userRepository)
                .findByEmailIgnoreCase("marko@example.com");
    }

    @Test
    void getUserByEmail_shouldThrowException_whenUserDoesNotExist() {
        when(userRepository.findByEmailIgnoreCase("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserByEmail("unknown@example.com")
        );
    }

    @Test
    void updateMyProfile_shouldUpdateProfileSuccessfully() {
        User user = createUser(1L, "Marko", "Markovic");

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFirstName("Nikola");
        request.setLastName("Nikolic");

        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(user));

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updateMyProfile(
                "marko@example.com",
                request
        );

        assertEquals("Nikola", result.getFirstName());
        assertEquals("Nikolic", result.getLastName());

        verify(userRepository).save(user);
    }

    @Test
    void updateMyProfile_shouldThrowException_whenUserDoesNotExist() {
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFirstName("Nikola");
        request.setLastName("Nikolic");

        when(userRepository.findByEmailIgnoreCase("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateMyProfile(
                        "unknown@example.com",
                        request
                )
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changePassword_shouldChangePasswordSuccessfully() {
        User user = createUser(1L, "Marko", "Markovic");
        user.setPasswordHash("oldEncodedPassword");

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("oldPassword");
        request.setNewPassword("newPassword123");

        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "oldPassword",
                "oldEncodedPassword"
        )).thenReturn(true);

        when(passwordEncoder.encode("newPassword123"))
                .thenReturn("newEncodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        userService.changePassword("marko@example.com", request);

        assertEquals("newEncodedPassword", user.getPasswordHash());

        verify(passwordEncoder).matches(
                "oldPassword",
                "oldEncodedPassword"
        );

        verify(passwordEncoder).encode("newPassword123");
        verify(userRepository).save(user);
    }

    @Test
    void changePassword_shouldThrowException_whenCurrentPasswordIsIncorrect() {
        User user = createUser(1L, "Marko", "Markovic");
        user.setPasswordHash("oldEncodedPassword");

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("wrongPassword");
        request.setNewPassword("newPassword123");

        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrongPassword",
                "oldEncodedPassword"
        )).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.changePassword(
                        "marko@example.com",
                        request
                )
        );

        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changePassword_shouldThrowException_whenUserDoesNotExist() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("oldPassword");
        request.setNewPassword("newPassword123");

        when(userRepository.findByEmailIgnoreCase("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.changePassword(
                        "unknown@example.com",
                        request
                )
        );

        verifyNoInteractions(passwordEncoder);
        verify(userRepository, never()).save(any(User.class));
    }

    private User createUser(Long id, String firstName, String lastName) {
        User user = new User();
        user.setId(id);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail("marko@example.com");
        return user;
    }
}
