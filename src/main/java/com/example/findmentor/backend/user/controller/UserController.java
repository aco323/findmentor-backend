package com.example.findmentor.backend.user.controller;

import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.dto.ChangePasswordRequest;
import com.example.findmentor.backend.user.dto.UpdateProfileRequest;
import com.example.findmentor.backend.user.dto.UserResponse;
import com.example.findmentor.backend.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {
    private final UserService userService;
    public UserController(UserService userService){
        this.userService = userService;
    }

    @GetMapping("/api/users/{id}")
    public UserResponse getUserById(@PathVariable("id") Long id) {

        User user = userService.getUserById(id);

        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
    @GetMapping("/api/users/me")
    public UserResponse getMyProfile(Authentication authentication) {

        User user = userService.getUserByEmail(authentication.getName());

        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
    @PutMapping("/api/users/me")
    public UserResponse updateMyProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication
    ) {

        User user = userService.updateMyProfile(
                authentication.getName(),
                request
        );

        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
    @PutMapping("/api/users/me/password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication
    ) {
        userService.changePassword(authentication.getName(), request);

        return ResponseEntity.noContent().build();
    }
}
