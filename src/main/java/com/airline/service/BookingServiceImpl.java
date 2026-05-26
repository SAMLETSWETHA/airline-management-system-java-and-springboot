package com.airline.service;

import com.airline.dto.*;
import com.airline.entity.*;
import com.airline.exception.InvalidBookingException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.repository.BookingRepository;
import com.airline.repository.FlightRepository;
import com.airline.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final UserRepository userRepository;

    @Autowired
    public BookingServiceImpl(BookingRepository bookingRepository, FlightRepository flightRepository, UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public BookingResponseDTO bookTicket(String username, BookingRequestDTO requestDTO) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        Flight flight = flightRepository.findById(requestDTO.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + requestDTO.getFlightId()));

        int passengerCount = requestDTO.getPassengers().size();
        if (flight.getAvailableSeats() < passengerCount) {
            throw new InvalidBookingException("Not enough available seats. Requested: " + passengerCount + 
                    ", Available: " + flight.getAvailableSeats());
        }

        // =========================================================================
        // DSA Algorithm: Smart Seating Grid Map Allocation
        // Tries to seat all passengers under this booking consecutively (together)
        // =========================================================================
        String allocatedSeatsString;
        if (requestDTO.getSeatNumber() != null && !requestDTO.getSeatNumber().isBlank()) {
            allocatedSeatsString = requestDTO.getSeatNumber();
        } else {
            List<String> allocatedSeatsList = allocateConsecutiveSeats(flight, passengerCount);
            allocatedSeatsString = String.join(", ", allocatedSeatsList);
        }

        double totalPrice = flight.getPrice() * passengerCount;
        String bookingId = generateUniqueBookingId();

        Booking booking = new Booking(bookingId, user, flight, allocatedSeatsString, totalPrice);

        for (PassengerDTO passengerDTO : requestDTO.getPassengers()) {
            Passenger passenger = new Passenger(
                    passengerDTO.getName(),
                    passengerDTO.getAge(),
                    passengerDTO.getGender(),
                    passengerDTO.getPassportNumber()
            );
            booking.addPassenger(passenger);
        }

        // Decrement available seats in flight
        flight.setAvailableSeats(flight.getAvailableSeats() - passengerCount);
        flightRepository.save(flight);

        Booking savedBooking = bookingRepository.save(booking);
        return convertToResponseDTO(savedBooking);
    }

    @Override
    @Transactional
    public BookingResponseDTO cancelBooking(String username, String bookingId) {
        Booking booking = bookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));

        User user = userRepository.findByUsername(username).orElse(null);
        boolean isAdmin = user != null && "ROLE_ADMIN".equalsIgnoreCase(user.getRole());
        
        if (!booking.getUser().getUsername().equalsIgnoreCase(username) && !isAdmin) {
            throw new InvalidBookingException("You are not authorized to cancel this booking");
        }

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new InvalidBookingException("Booking is already cancelled");
        }

        booking.setStatus("CANCELLED");

        // Restitute available seats in flight
        Flight flight = booking.getFlight();
        int passengerCount = booking.getPassengers().size();
        flight.setAvailableSeats(flight.getAvailableSeats() + passengerCount);
        flightRepository.save(flight);

        Booking savedBooking = bookingRepository.save(booking);
        return convertToResponseDTO(savedBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDTO> viewBookingHistory(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        
        List<Booking> bookings = bookingRepository.findByUser(user);
        return bookings.stream().map(this::convertToResponseDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponseDTO getBookingDetails(String bookingId) {
        Booking booking = bookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));
        return convertToResponseDTO(booking);
    }

    // =========================================================================
    // DSA Algorithm: Smart Consecutive Seat Map search (Greedy/Matrix - O(Rows * Seats))
    // Finds and allocates adjacent/consecutive seats in the row matrix
    // =========================================================================
    private List<String> allocateConsecutiveSeats(Flight flight, int passengerCount) {
        // 1. Fetch active seats booked for this flight
        List<Booking> activeBookings = bookingRepository.findByFlightIdAndStatusNot(flight.getId(), "CANCELLED");

        // 2. Map 6 columns (A=0, B=1, C=2, D=3, E=4, F=5) for the total row capacity
        int totalRows = (flight.getTotalSeats() / 6) + 1;
        boolean[][] occupiedGrid = new boolean[totalRows + 1][6]; // false = open, true = occupied

        for (Booking b : activeBookings) {
            if (b.getSeatNumber() != null) {
                String[] seats = b.getSeatNumber().split(",\\s*");
                for (String seat : seats) {
                    try {
                        char colChar = seat.charAt(seat.length() - 1);
                        int col = colChar - 'A';
                        int row = Integer.parseInt(seat.substring(0, seat.length() - 1));
                        if (row >= 1 && row <= totalRows && col >= 0 && col < 6) {
                            occupiedGrid[row][col] = true;
                        }
                    } catch (Exception ignored) {}
                }
            }
        }

        List<String> allocated = new ArrayList<>();

        // 3. Search for N consecutive available seats in the same row
        for (int row = 1; row <= totalRows; row++) {
            for (int startCol = 0; startCol <= 6 - passengerCount; startCol++) {
                boolean allAvailable = true;
                for (int k = 0; k < passengerCount; k++) {
                    if (occupiedGrid[row][startCol + k]) {
                        allAvailable = false;
                        break;
                    }
                }
                if (allAvailable) {
                    // Success: Allocate adjacent seats together!
                    for (int k = 0; k < passengerCount; k++) {
                        char seatLetter = (char) ('A' + startCol + k);
                        allocated.add(row + "" + seatLetter);
                    }
                    return allocated;
                }
            }
        }

        // 4. Fallback: Allocate any random individual open seats
        for (int row = 1; row <= totalRows; row++) {
            for (int col = 0; col < 6; col++) {
                if (!occupiedGrid[row][col]) {
                    char seatLetter = (char) ('A' + col);
                    allocated.add(row + "" + seatLetter);
                    if (allocated.size() == passengerCount) {
                        return allocated;
                    }
                }
            }
        }

        // 5. Ultimate Math-based Random Allocation if grid bounds are exhausted
        while (allocated.size() < passengerCount) {
            int seatNum = (int) (Math.random() * flight.getTotalSeats()) + 1;
            char rowChar = (char) ('A' + (seatNum % 6));
            int rowNum = (seatNum / 6) + 1;
            allocated.add(rowNum + "" + rowChar);
        }

        return allocated;
    }

    private String generateUniqueBookingId() {
        String alphanumeric = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder("AL-");
        for (int i = 0; i < 6; i++) {
            int index = (int) (Math.random() * alphanumeric.length());
            sb.append(alphanumeric.charAt(index));
        }
        String bookingId = sb.toString();
        if (bookingRepository.existsByBookingId(bookingId)) {
            return generateUniqueBookingId();
        }
        return bookingId;
    }

    private BookingResponseDTO convertToResponseDTO(Booking booking) {
        FlightDTO flightDTO = new FlightDTO(
                booking.getFlight().getId(),
                booking.getFlight().getFlightNumber(),
                booking.getFlight().getAirline(),
                booking.getFlight().getSource(),
                booking.getFlight().getDestination(),
                booking.getFlight().getDepartureTime(),
                booking.getFlight().getArrivalTime(),
                booking.getFlight().getTotalSeats(),
                booking.getFlight().getAvailableSeats(),
                booking.getFlight().getPrice()
        );

        List<PassengerDTO> passengerDTOs = booking.getPassengers().stream().map(p -> new PassengerDTO(
                p.getName(),
                p.getAge(),
                p.getGender(),
                p.getPassportNumber()
        )).collect(Collectors.toList());

        return new BookingResponseDTO(
                booking.getBookingId(),
                booking.getUser().getUsername(),
                flightDTO,
                booking.getBookingDate(),
                booking.getStatus(),
                booking.getSeatNumber(),
                booking.getPricePaid(),
                passengerDTOs
        );
    }
}
