
package com.example.findmentor.backend.user.controller;

import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.dto.ChangePasswordRequest;
import com.example.findmentor.backend.user.dto.PublicUserResponse;
import com.example.findmentor.backend.user.dto.UpdateProfileRequest;
import com.example.findmentor.backend.user.dto.UserResponse;
import com.example.findmentor.backend.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Tag(
        name = "Users",
        description = "Endpoints for user profiles and account management"
)
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Get user by ID",
            description = "Returns public profile information for a specific user."
    )
    @GetMapping("/{id}")
    public PublicUserResponse getUserById(@PathVariable("id") Long id) {

        User user = userService.getUserById(id);

        return new PublicUserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getCreatedAt()
        );
    }

    @Operation(
            summary = "Get current user profile",
            description = "Returns the profile of the currently authenticated user."
    )
    @GetMapping("/me")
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

    @Operation(
            summary = "Update current user profile",
            description = "Updates the first name and last name of the authenticated user."
    )
    @PutMapping("/me")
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

    @Operation(
            summary = "Change password",
            description = "Changes the password of the currently authenticated user."
    )
    @PutMapping("/me/password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication
    ) {

        userService.changePassword(authentication.getName(), request);

        return ResponseEntity.noContent().build();
    }
}
