package com.airline.service;

import com.airline.dto.BookingResponseDTO;
import com.airline.dto.PassengerDTO;
import java.util.List;

public interface AdminService {
    List<BookingResponseDTO> viewAllBookings();
    List<PassengerDTO> viewAllPassengerRecords();
    void seedAdminUser();
}
