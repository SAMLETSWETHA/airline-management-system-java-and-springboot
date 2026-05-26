package com.airline.controller;

import com.airline.dto.BookingResponseDTO;
import com.airline.dto.PassengerDTO;
import com.airline.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    @Autowired
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // 1. Admin Login (Authenticated Admin - Basic Auth helper)
    @GetMapping("/login")
    public ResponseEntity<Map<String, Object>> adminLogin(Principal principal) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Administrator login successful");
        response.put("adminUsername", principal.getName());
        response.put("role", "ROLE_ADMIN");
        return ResponseEntity.ok(response);
    }

    // 2. View All Bookings (Admin Only)
    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponseDTO>> viewAllBookings() {
        List<BookingResponseDTO> response = adminService.viewAllBookings();
        return ResponseEntity.ok(response);
    }

    // 3. View All Passenger Records (Admin Only)
    @GetMapping("/passengers")
    public ResponseEntity<List<PassengerDTO>> viewAllPassengerRecords() {
        List<PassengerDTO> response = adminService.viewAllPassengerRecords();
        return ResponseEntity.ok(response);
    }
}
