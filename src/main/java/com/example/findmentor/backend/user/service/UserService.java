package com.example.findmentor.backend.user.service;

import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }
    public User getUserById(Long id){
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User with id: " + id + " is not found"));
    }
}
