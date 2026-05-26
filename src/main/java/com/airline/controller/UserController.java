package com.airline.controller;

import com.airline.dto.UserRegisterDTO;
import com.airline.dto.UserResponseDTO;
import com.airline.dto.UserUpdateDTO;
import com.airline.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // 1. Register User (Public)
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> registerUser(@Valid @RequestBody UserRegisterDTO registerDTO) {
        UserResponseDTO response = userService.registerUser(registerDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 2. Login User (Authenticated - Basic Auth client validation helper)
    @GetMapping("/login")
    public ResponseEntity<UserResponseDTO> loginUser(Principal principal) {
        UserResponseDTO response = userService.viewProfile(principal.getName());
        return ResponseEntity.ok(response);
    }

    // 3. View Profile (Authenticated User)
    @GetMapping("/profile")
    public ResponseEntity<UserResponseDTO> viewProfile(Principal principal) {
        UserResponseDTO response = userService.viewProfile(principal.getName());
        return ResponseEntity.ok(response);
    }

    // 4. Update Profile (Authenticated User)
    @PutMapping("/profile")
    public ResponseEntity<UserResponseDTO> updateProfile(Principal principal, 
                                                         @Valid @RequestBody UserUpdateDTO updateDTO) {
        UserResponseDTO response = userService.updateProfile(principal.getName(), updateDTO);
        return ResponseEntity.ok(response);
    }
}
