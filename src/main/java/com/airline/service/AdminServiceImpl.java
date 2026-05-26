package com.airline.service;

import com.airline.dto.*;
import com.airline.entity.*;
import com.airline.repository.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    private final BookingRepository bookingRepository;
    private final PassengerRepository passengerRepository;
    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final FlightRepository flightRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AdminServiceImpl(BookingRepository bookingRepository, PassengerRepository passengerRepository,
                            AdminRepository adminRepository, UserRepository userRepository,
                            FlightRepository flightRepository, PasswordEncoder passwordEncoder) {
        this.bookingRepository = bookingRepository;
        this.passengerRepository = passengerRepository;
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.flightRepository = flightRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDTO> viewAllBookings() {
        return bookingRepository.findAll().stream().map(this::convertToResponseDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PassengerDTO> viewAllPassengerRecords() {
        return passengerRepository.findAll().stream().map(p -> new PassengerDTO(
                p.getName(),
                p.getAge(),
                p.getGender(),
                p.getPassportNumber()
        )).collect(Collectors.toList());
    }

    @Override
    @PostConstruct
    @Transactional
    public void seedAdminUser() {
        // Seed default admin if none exists
        if (adminRepository.count() == 0) {
            Admin admin = new Admin(
                    "admin",
                    passwordEncoder.encode("admin123"),
                    "admin@airline.com"
            );
            adminRepository.save(admin);
            System.out.println(">>> SEED: Default admin created (username: 'admin', password: 'admin123')");
        }

        // Seed a default user for testing if none exists
        if (userRepository.count() == 0) {
            User user = new User(
                    "user",
                    passwordEncoder.encode("user123"),
                    "user@airline.com",
                    "123-456-7890"
            );
            userRepository.save(user);
            System.out.println(">>> SEED: Default user created (username: 'user', password: 'user123')");
        }

        // Seed some flights if none exist to make testing and search flights API fully functional immediately
        if (flightRepository.count() == 0) {
            flightRepository.save(new Flight(
                    "AI-101",
                    "Air India",
                    "New York",
                    "Mumbai",
                    LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(2).withHour(23).withMinute(30).withSecond(0).withNano(0),
                    180,
                    180,
                    850.00
            ));
            flightRepository.save(new Flight(
                    "UA-242",
                    "United Airlines",
                    "London",
                    "New York",
                    LocalDateTime.now().plusDays(3).withHour(14).withMinute(15).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(3).withHour(17).withMinute(45).withSecond(0).withNano(0),
                    220,
                    220,
                    620.00
            ));
            flightRepository.save(new Flight(
                    "EM-303",
                    "Emirates",
                    "Dubai",
                    "London",
                    LocalDateTime.now().plusDays(1).withHour(8).withMinute(30).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(1).withHour(13).withMinute(0).withSecond(0).withNano(0),
                    350,
                    350,
                    450.00
            ));
            flightRepository.save(new Flight(
                    "IG-404",
                    "IndiGo",
                    "Hyderabad",
                    "Bangalore",
                    LocalDateTime.now().plusDays(2).withHour(9).withMinute(15).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(2).withHour(10).withMinute(30).withSecond(0).withNano(0),
                    180,
                    180,
                    80.00
            ));
            flightRepository.save(new Flight(
                    "AI-505",
                    "Air India",
                    "Hyderabad",
                    "Mumbai",
                    LocalDateTime.now().plusDays(1).withHour(15).withMinute(45).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(1).withHour(17).withMinute(15).withSecond(0).withNano(0),
                    180,
                    180,
                    120.00
            ));
            flightRepository.save(new Flight(
                    "QA-606",
                    "Qatar Airways",
                    "Hyderabad",
                    "Dubai",
                    LocalDateTime.now().plusDays(3).withHour(4).withMinute(0).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(3).withHour(7).withMinute(30).withSecond(0).withNano(0),
                    250,
                    250,
                    350.00
            ));
            System.out.println(">>> SEED: Default flights seeded successfully!");
        }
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
