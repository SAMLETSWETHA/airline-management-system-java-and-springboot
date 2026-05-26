package com.airline.controller;

import com.airline.dto.BookingRequestDTO;
import com.airline.dto.BookingResponseDTO;
import com.airline.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    @Autowired
    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // 1. Book Ticket (Authenticated User)
    @PostMapping("/book")
    public ResponseEntity<BookingResponseDTO> bookTicket(Principal principal,
                                                         @Valid @RequestBody BookingRequestDTO requestDTO) {
        BookingResponseDTO response = bookingService.bookTicket(principal.getName(), requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 2. Cancel Booking (Authenticated User / Admin)
    @PostMapping("/cancel/{bookingId}")
    public ResponseEntity<BookingResponseDTO> cancelBooking(Principal principal,
                                                             @PathVariable String bookingId) {
        BookingResponseDTO response = bookingService.cancelBooking(principal.getName(), bookingId);
        return ResponseEntity.ok(response);
    }

    // 3. View Booking History (Authenticated User)
    @GetMapping("/history")
    public ResponseEntity<List<BookingResponseDTO>> viewBookingHistory(Principal principal) {
        List<BookingResponseDTO> response = bookingService.viewBookingHistory(principal.getName());
        return ResponseEntity.ok(response);
    }

    // 4. View Specific Booking Details (Authenticated Owner or Admin Only)
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponseDTO> getBookingDetails(Authentication authentication,
                                                                 @PathVariable String bookingId) {
        BookingResponseDTO booking = bookingService.getBookingDetails(bookingId);
        
        // Authorization: Check if authenticated user is the owner OR is an administrator
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        boolean isOwner = booking.getUsername().equalsIgnoreCase(authentication.getName());

        if (!isOwner && !isAdmin) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN); // 403 Forbidden
        }

        return ResponseEntity.ok(booking);
    }
}
