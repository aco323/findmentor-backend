package com.example.findmentor.backend.user.controller;

import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.dto.UserResponse;
import com.example.findmentor.backend.user.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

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
}
