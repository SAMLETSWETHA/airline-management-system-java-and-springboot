package com.airline.service;

import com.airline.dto.UserLoginDTO;
import com.airline.dto.UserRegisterDTO;
import com.airline.dto.UserResponseDTO;
import com.airline.dto.UserUpdateDTO;

public interface UserService {
    UserResponseDTO registerUser(UserRegisterDTO registerDTO);
    UserResponseDTO viewProfile(String username);
    UserResponseDTO updateProfile(String username, UserUpdateDTO updateDTO);
}
