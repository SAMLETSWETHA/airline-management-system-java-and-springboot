package com.airline.service;

import com.airline.dto.BookingRequestDTO;
import com.airline.dto.BookingResponseDTO;
import java.util.List;

public interface BookingService {
    BookingResponseDTO bookTicket(String username, BookingRequestDTO requestDTO);
    BookingResponseDTO cancelBooking(String username, String bookingId);
    List<BookingResponseDTO> viewBookingHistory(String username);
    BookingResponseDTO getBookingDetails(String bookingId);
}
