package com.airline.service;

import com.airline.dto.FlightDTO;
import java.util.List;

public interface FlightService {
    FlightDTO addFlight(FlightDTO flightDTO);
    FlightDTO updateFlight(Long id, FlightDTO flightDTO);
    void deleteFlight(Long id);
    List<FlightDTO> searchFlights(String source, String destination, String sortBy);
    List<FlightDTO> viewAllFlights(String sortBy);
    FlightDTO getFlightById(Long id);
}
