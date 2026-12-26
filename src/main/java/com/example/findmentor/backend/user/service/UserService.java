package com.example.findmentor.backend.user.service;

import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.dto.ChangePasswordRequest;
import com.example.findmentor.backend.user.dto.UpdateProfileRequest;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public User getUserById(Long id){
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User with id: " + id + " is not found"));
    }
    public User getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User with email " + email + " is not found"
                ));
    }
    @Transactional
    public User updateMyProfile(String email, UpdateProfileRequest request) {
        User user = getUserByEmail(email);

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        return userRepository.save(user);
    }
    @Transactional
    public void changePassword(
            String email,
            ChangePasswordRequest request
    ) {
        User user = getUserByEmail(email);

        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPasswordHash()
        )) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        user.setPasswordHash(
                passwordEncoder.encode(request.getNewPassword())
        );

        userRepository.save(user);
    }
}
