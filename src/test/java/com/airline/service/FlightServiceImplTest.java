package com.airline.service;

import com.airline.dto.FlightDTO;
import com.airline.entity.Flight;
import com.airline.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FlightServiceImplTest {

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private FlightServiceImpl flightService;

    private List<Flight> mockFlights;

    @BeforeEach
    public void setUp() {
        mockFlights = new ArrayList<>();
        // Seed 3 flights out of order by price and departure time to test MergeSort DSA
        mockFlights.add(new Flight("AI-101", "Air India", "New York", "Mumbai",
                LocalDateTime.now().plusDays(5), LocalDateTime.now().plusDays(5).plusHours(12),
                180, 180, 850.00));
        mockFlights.add(new Flight("UA-202", "United Airlines", "London", "New York",
                LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusHours(8),
                220, 220, 420.00));
        mockFlights.add(new Flight("EM-303", "Emirates", "Dubai", "London",
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(7),
                300, 300, 650.00));
    }

    @Test
    public void testViewAllFlights_CustomSortByPrice_DSA() {
        // Arrange
        when(flightRepository.findAll()).thenReturn(mockFlights);

        // Act - Sort by Price (Ascending: UA-202 ($420) -> EM-303 ($650) -> AI-101 ($850))
        List<FlightDTO> sortedFlights = flightService.viewAllFlights("price");

        // Assert
        assertNotNull(sortedFlights);
        assertEquals(3, sortedFlights.size());
        assertEquals("UA-202", sortedFlights.get(0).getFlightNumber()); // Lowest price first
        assertEquals("EM-303", sortedFlights.get(1).getFlightNumber());
        assertEquals("AI-101", sortedFlights.get(2).getFlightNumber()); // Highest price last
    }

    @Test
    public void testViewAllFlights_CustomSortByDeparture_DSA() {
        // Arrange
        when(flightRepository.findAll()).thenReturn(mockFlights);

        // Act - Sort by Departure Time (Ascending: EM-303 (1 day) -> UA-202 (2 days) -> AI-101 (5 days))
        List<FlightDTO> sortedFlights = flightService.viewAllFlights("departure");

        // Assert
        assertNotNull(sortedFlights);
        assertEquals(3, sortedFlights.size());
        assertEquals("EM-303", sortedFlights.get(0).getFlightNumber()); // Earliest departure first
        assertEquals("UA-202", sortedFlights.get(1).getFlightNumber());
        assertEquals("AI-101", sortedFlights.get(2).getFlightNumber()); // Latest departure last
    }

    @Test
    public void testBinarySearchByFlightNumber_DSA() {
        // Arrange
        // Sort flight array by Flight Number to satisfy Binary Search pre-condition (AI-101 -> EM-303 -> UA-202)
        List<Flight> sortedFlights = new ArrayList<>();
        sortedFlights.add(mockFlights.get(0)); // AI-101
        sortedFlights.add(mockFlights.get(2)); // EM-303
        sortedFlights.add(mockFlights.get(1)); // UA-202

        // Act
        int foundIndex = flightService.binarySearchByFlightNumber(sortedFlights, "EM-303");
        int notFoundIndex = flightService.binarySearchByFlightNumber(sortedFlights, "AI-999");

        // Assert
        assertEquals(1, foundIndex); // EM-303 is at index 1
        assertEquals(-1, notFoundIndex); // AI-999 does not exist
    }
}
