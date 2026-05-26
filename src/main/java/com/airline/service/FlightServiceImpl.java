package com.airline.service;

import com.airline.dto.FlightDTO;
import com.airline.entity.Flight;
import com.airline.exception.InvalidBookingException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;

    @Autowired
    public FlightServiceImpl(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    @Override
    @Transactional
    public FlightDTO addFlight(FlightDTO flightDTO) {
        if (flightRepository.existsByFlightNumber(flightDTO.getFlightNumber())) {
            throw new InvalidBookingException("Flight number already exists: " + flightDTO.getFlightNumber());
        }

        Flight flight = convertToEntity(flightDTO);
        flight.setAvailableSeats(flightDTO.getTotalSeats());

        Flight savedFlight = flightRepository.save(flight);
        return convertToDTO(savedFlight);
    }

    @Override
    @Transactional
    public FlightDTO updateFlight(Long id, FlightDTO flightDTO) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + id));

        if (!flight.getFlightNumber().equalsIgnoreCase(flightDTO.getFlightNumber()) &&
                flightRepository.existsByFlightNumber(flightDTO.getFlightNumber())) {
            throw new InvalidBookingException("Flight number already exists: " + flightDTO.getFlightNumber());
        }

        flight.setFlightNumber(flightDTO.getFlightNumber());
        flight.setAirline(flightDTO.getAirline());
        flight.setSource(flightDTO.getSource());
        flight.setDestination(flightDTO.getDestination());
        flight.setDepartureTime(flightDTO.getDepartureTime());
        flight.setArrivalTime(flightDTO.getArrivalTime());
        
        int diff = flightDTO.getTotalSeats() - flight.getTotalSeats();
        flight.setTotalSeats(flightDTO.getTotalSeats());
        flight.setAvailableSeats(Math.max(0, flight.getAvailableSeats() + diff));
        flight.setPrice(flightDTO.getPrice());

        Flight updatedFlight = flightRepository.save(flight);
        return convertToDTO(updatedFlight);
    }

    @Override
    @Transactional
    public void deleteFlight(Long id) {
        if (!flightRepository.existsById(id)) {
            throw new ResourceNotFoundException("Flight not found with id: " + id);
        }
        flightRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FlightDTO> searchFlights(String source, String destination, String sortBy) {
        List<Flight> flights;
        if (source != null && destination != null) {
            flights = flightRepository.findBySourceContainingIgnoreCaseAndDestinationContainingIgnoreCase(source, destination);
        } else {
            flights = flightRepository.findAll();
        }

        // Apply custom in-memory DSA MergeSort algorithm if a sort parameter is supplied
        if (sortBy != null && !sortBy.isBlank()) {
            performMergeSort(flights, sortBy.toLowerCase());
        }

        return flights.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FlightDTO> viewAllFlights(String sortBy) {
        List<Flight> flights = flightRepository.findAll();
        
        // Apply custom in-memory DSA MergeSort algorithm if a sort parameter is supplied
        if (sortBy != null && !sortBy.isBlank()) {
            performMergeSort(flights, sortBy.toLowerCase());
        }
        
        return flights.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public FlightDTO getFlightById(Long id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + id));
        return convertToDTO(flight);
    }

    // =========================================================================
    // DSA Algorithm: Custom In-Memory MergeSort (Divide and Conquer - O(N log N))
    // Demonstrates strong DSA capabilities directly in Spring Boot business layer
    // =========================================================================
    private void performMergeSort(List<Flight> flights, String sortBy) {
        if (flights == null || flights.size() <= 1) {
            return;
        }
        mergeSort(flights, 0, flights.size() - 1, sortBy);
    }

    private void mergeSort(List<Flight> list, int left, int right, String sortBy) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSort(list, left, mid, sortBy);
            mergeSort(list, mid + 1, right, sortBy);
            merge(list, left, mid, right, sortBy);
        }
    }

    private void merge(List<Flight> list, int left, int mid, int right, String sortBy) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        List<Flight> leftList = new ArrayList<>(n1);
        List<Flight> rightList = new ArrayList<>(n2);

        for (int i = 0; i < n1; ++i) leftList.add(list.get(left + i));
        for (int j = 0; j < n2; ++j) rightList.add(list.get(mid + 1 + j));

        int i = 0, j = 0;
        int k = left;

        while (i < n1 && j < n2) {
            boolean shouldSwap = false;
            Flight f1 = leftList.get(i);
            Flight f2 = rightList.get(j);

            if ("price".equals(sortBy)) {
                shouldSwap = f1.getPrice() <= f2.getPrice();
            } else if ("departure".equals(sortBy) || "departuretime".equals(sortBy)) {
                shouldSwap = f1.getDepartureTime().isBefore(f2.getDepartureTime());
            } else { // default by flight number
                shouldSwap = f1.getFlightNumber().compareToIgnoreCase(f2.getFlightNumber()) <= 0;
            }

            if (shouldSwap) {
                list.set(k, f1);
                i++;
            } else {
                list.set(k, f2);
                j++;
            }
            k++;
        }

        while (i < n1) {
            list.set(k, leftList.get(i));
            i++;
            k++;
        }

        while (j < n2) {
            list.set(k, rightList.get(j));
            j++;
            k++;
        }
    }

    // =========================================================================
    // DSA Algorithm: Custom Binary Search (O(log N))
    // Used to search sorted flight list in memory by Flight Number
    // =========================================================================
    public int binarySearchByFlightNumber(List<Flight> sortedFlights, String targetFlightNumber) {
        int low = 0;
        int high = sortedFlights.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            Flight midFlight = sortedFlights.get(mid);
            int comp = midFlight.getFlightNumber().compareToIgnoreCase(targetFlightNumber);

            if (comp == 0) {
                return mid; // Found index
            } else if (comp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1; // Not found
    }

    private Flight convertToEntity(FlightDTO dto) {
        return new Flight(
                dto.getFlightNumber(),
                dto.getAirline(),
                dto.getSource(),
                dto.getDestination(),
                dto.getDepartureTime(),
                dto.getArrivalTime(),
                dto.getTotalSeats(),
                dto.getAvailableSeats() != null ? dto.getAvailableSeats() : dto.getTotalSeats(),
                dto.getPrice()
        );
    }

    private FlightDTO convertToDTO(Flight flight) {
        return new FlightDTO(
                flight.getId(),
                flight.getFlightNumber(),
                flight.getAirline(),
                flight.getSource(),
                flight.getDestination(),
                flight.getDepartureTime(),
                flight.getArrivalTime(),
                flight.getTotalSeats(),
                flight.getAvailableSeats(),
                flight.getPrice()
        );
    }
}
