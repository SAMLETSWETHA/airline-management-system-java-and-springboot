package com.airline.service;

import com.airline.dto.*;
import com.airline.entity.*;
import com.airline.exception.InvalidBookingException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.repository.BookingRepository;
import com.airline.repository.FlightRepository;
import com.airline.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User testUser;
    private Flight testFlight;
    private BookingRequestDTO testRequest;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        testUser = new User("johndoe", "hashedpass", "john@example.com", "123-456-7890");
        testFlight = new Flight("AI-101", "Air India", "New York", "Mumbai",
                LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusHours(12),
                180, 180, 850.00);
        testFlight.setId(1L);

        List<PassengerDTO> passengers = new ArrayList<>();
        passengers.add(new PassengerDTO("Alice Doe", 28, "Female", "P12345"));
        passengers.add(new PassengerDTO("Bob Doe", 32, "Male", "P67890"));

        testRequest = new BookingRequestDTO(1L, passengers, "");
    }

    @Test
    public void testBookTicket_Success() {
        // Arrange
        when(userRepository.findByUsername("johndoe")).thenReturn(Optional.of(testUser));
        when(flightRepository.findById(1L)).thenReturn(Optional.of(testFlight));
        when(bookingRepository.findByFlightIdAndStatusNot(1L, "CANCELLED")).thenReturn(Collections.emptyList());
        when(bookingRepository.existsByBookingId(anyString())).thenReturn(false);

        // Capture mock save behavior
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking b = invocation.getArgument(0);
            b.setId(10L);
            return b;
        });

        // Act
        BookingResponseDTO response = bookingService.bookTicket("johndoe", testRequest);

        // Assert
        assertNotNull(response);
        assertEquals("johndoe", response.getUsername());
        assertEquals("AI-101", response.getFlight().getFlightNumber());
        assertEquals(2, response.getPassengers().size());
        assertEquals(178, testFlight.getAvailableSeats()); // Decreased seats
        assertTrue(response.getSeatNumber().contains("1A")); // Custom DSA seat alloc starting at 1A, 1B
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    public void testBookTicket_FlightNotFound() {
        // Arrange
        when(userRepository.findByUsername("johndoe")).thenReturn(Optional.of(testUser));
        when(flightRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            bookingService.bookTicket("johndoe", testRequest);
        });
    }

    @Test
    public void testBookTicket_NotEnoughSeats() {
        // Arrange
        testFlight.setAvailableSeats(1); // Only 1 available, but we request 2
        when(userRepository.findByUsername("johndoe")).thenReturn(Optional.of(testUser));
        when(flightRepository.findById(1L)).thenReturn(Optional.of(testFlight));

        // Act & Assert
        assertThrows(InvalidBookingException.class, () -> {
            bookingService.bookTicket("johndoe", testRequest);
        });
    }

    @Test
    public void testCancelBooking_Success() {
        // Arrange
        Booking booking = new Booking("AL-123456", testUser, testFlight, "1A, 1B", 1700.0);
        booking.addPassenger(new Passenger("Alice Doe", 28, "Female", "P12345"));
        booking.addPassenger(new Passenger("Bob Doe", 32, "Male", "P67890"));
        testFlight.setAvailableSeats(178); // Initial state

        when(bookingRepository.findByBookingId("AL-123456")).thenReturn(Optional.of(booking));
        when(userRepository.findByUsername("johndoe")).thenReturn(Optional.of(testUser));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        // Act
        BookingResponseDTO response = bookingService.cancelBooking("johndoe", "AL-123456");

        // Assert
        assertNotNull(response);
        assertEquals("CANCELLED", response.getStatus());
        assertEquals(180, testFlight.getAvailableSeats()); // Seats restored
        verify(bookingRepository, times(1)).save(booking);
    }
}
