package com.airline.controller;

import com.airline.dto.FlightDTO;
import com.airline.service.FlightService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightService flightService;

    @Autowired
    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    // 1. Add Flight (Admin Only)
    @PostMapping
    public ResponseEntity<FlightDTO> addFlight(@Valid @RequestBody FlightDTO flightDTO) {
        FlightDTO response = flightService.addFlight(flightDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 2. Update Flight (Admin Only)
    @PutMapping("/{id}")
    public ResponseEntity<FlightDTO> updateFlight(@PathVariable Long id, @Valid @RequestBody FlightDTO flightDTO) {
        FlightDTO response = flightService.updateFlight(id, flightDTO);
        return ResponseEntity.ok(response);
    }

    // 3. Delete Flight (Admin Only)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFlight(@PathVariable Long id) {
        flightService.deleteFlight(id);
        return ResponseEntity.noContent().build();
    }

    // 4. Search Flights (Public) - Supports optional in-memory DSA sorting
    @GetMapping("/search")
    public ResponseEntity<List<FlightDTO>> searchFlights(@RequestParam(required = false) String source,
                                                         @RequestParam(required = false) String destination,
                                                         @RequestParam(required = false) String sortBy) {
        List<FlightDTO> response = flightService.searchFlights(source, destination, sortBy);
        return ResponseEntity.ok(response);
    }

    // 5. View All Flights (Public) - Supports optional in-memory DSA sorting
    @GetMapping("/view-all")
    public ResponseEntity<List<FlightDTO>> viewAllFlights(@RequestParam(required = false) String sortBy) {
        List<FlightDTO> response = flightService.viewAllFlights(sortBy);
        return ResponseEntity.ok(response);
    }

    // 6. Get Flight By ID (Public)
    @GetMapping("/{id}")
    public ResponseEntity<FlightDTO> getFlightById(@PathVariable Long id) {
        FlightDTO response = flightService.getFlightById(id);
        return ResponseEntity.ok(response);
    }
}
