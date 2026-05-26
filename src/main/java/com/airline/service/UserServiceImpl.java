package com.airline.service;

import com.airline.dto.UserRegisterDTO;
import com.airline.dto.UserResponseDTO;
import com.airline.dto.UserUpdateDTO;
import com.airline.entity.User;
import com.airline.exception.InvalidBookingException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponseDTO registerUser(UserRegisterDTO registerDTO) {
        if (userRepository.existsByUsername(registerDTO.getUsername())) {
            throw new InvalidBookingException("Username already exists");
        }
        if (userRepository.existsByEmail(registerDTO.getEmail())) {
            throw new InvalidBookingException("Email already registered");
        }

        User user = new User(
                registerDTO.getUsername(),
                passwordEncoder.encode(registerDTO.getPassword()),
                registerDTO.getEmail(),
                registerDTO.getPhone()
        );

        User savedUser = userRepository.save(user);
        return convertToResponseDTO(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO viewProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        return convertToResponseDTO(user);
    }

    @Override
    @Transactional
    public UserResponseDTO updateProfile(String username, UserUpdateDTO updateDTO) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

        if (updateDTO.getEmail() != null && !updateDTO.getEmail().equalsIgnoreCase(user.getEmail())) {
            if (userRepository.existsByEmail(updateDTO.getEmail())) {
                throw new InvalidBookingException("Email already taken");
            }
            user.setEmail(updateDTO.getEmail());
        }

        if (updateDTO.getPhone() != null) {
            user.setPhone(updateDTO.getPhone());
        }

        if (updateDTO.getPassword() != null && !updateDTO.getPassword().isBlank()) {
            if (!updateDTO.getPassword().matches("^(?=.*[A-Z])(?=.*\\d).{8,}$")) {
                throw new com.airline.exception.InvalidBookingException("Password must be at least 8 characters long, contain at least one uppercase letter, and at least one numeric digit");
            }
            user.setPassword(passwordEncoder.encode(updateDTO.getPassword()));
        }

        User updatedUser = userRepository.save(user);
        return convertToResponseDTO(updatedUser);
    }

    private UserResponseDTO convertToResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
