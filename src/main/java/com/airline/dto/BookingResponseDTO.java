package com.airline.dto;

import java.time.LocalDateTime;
import java.util.List;

public class BookingResponseDTO {
    private String bookingId;
    private String username;
    private FlightDTO flight;
    private LocalDateTime bookingDate;
    private String status;
    private String seatNumber;
    private Double pricePaid;
    private List<PassengerDTO> passengers;

    public BookingResponseDTO() {
    }

    public BookingResponseDTO(String bookingId, String username, FlightDTO flight, LocalDateTime bookingDate,
                              String status, String seatNumber, Double pricePaid, List<PassengerDTO> passengers) {
        this.bookingId = bookingId;
        this.username = username;
        this.flight = flight;
        this.bookingDate = bookingDate;
        this.status = status;
        this.seatNumber = seatNumber;
        this.pricePaid = pricePaid;
        this.passengers = passengers;
    }

    // Getters and Setters
    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public FlightDTO getFlight() {
        return flight;
    }

    public void setFlight(FlightDTO flight) {
        this.flight = flight;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public Double getPricePaid() {
        return pricePaid;
    }

    public void setPricePaid(Double pricePaid) {
        this.pricePaid = pricePaid;
    }

    public List<PassengerDTO> getPassengers() {
        return passengers;
    }

    public void setPassengers(List<PassengerDTO> passengers) {
        this.passengers = passengers;
    }
}
