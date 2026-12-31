package com.travelplanner.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.travelplanner.dto.TripRequest;
import com.travelplanner.entity.Trip;
import com.travelplanner.service.TripService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripService tripService;

    // Constructor Dependency Injection

    public TripController(TripService tripService) {

        this.tripService = tripService;
    }

    // 1. Create Trip

    @PostMapping("/user/{userId}")
    public ResponseEntity<Trip> createTrip(
            @PathVariable("userId") Integer userId,
            @Valid @RequestBody TripRequest request) {

        Trip trip = request.toEntity();

        Trip savedTrip = tripService.createTrip(
                userId, trip);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedTrip);
    }

    // 2. View All Trips

    @GetMapping
    public ResponseEntity<List<Trip>> getAllTrips() {

        List<Trip> trips = tripService.getAllTrips();

        return ResponseEntity.ok(trips);
    }

    // 3. View Trip By ID

    @GetMapping("/{tripId}")
    public ResponseEntity<Trip> getTripById(
            @PathVariable("tripId") Integer tripId) {

        Trip trip = tripService.getTripById(tripId);

        return ResponseEntity.ok(trip);
    }

    // 4. Update Trip

    @PutMapping("/{tripId}")
    public ResponseEntity<Trip> updateTrip(
            @PathVariable("tripId") Integer tripId,
            @Valid @RequestBody TripRequest request) {

        Trip trip = request.toEntity();

        Trip updatedTrip = tripService.updateTrip(
                tripId, trip);

        return ResponseEntity.ok(updatedTrip);
    }

    // 5. Delete Trip

    @DeleteMapping("/{tripId}")
    public ResponseEntity<Void> deleteTrip(
            @PathVariable("tripId") Integer tripId) {

        tripService.deleteTrip(tripId);

        return ResponseEntity.noContent().build();
    }

    // 6. Search Trips By Destination

    @GetMapping("/search")
    public ResponseEntity<List<Trip>> searchTrips(
            @RequestParam("destination")
            String destination) {

        List<Trip> trips =
                tripService.searchByDestination(
                        destination);

        return ResponseEntity.ok(trips);
    }

    // 7. Filter Trips By Month

    @GetMapping("/month")
    public ResponseEntity<List<Trip>> filterByMonth(
            @RequestParam("month") int month) {

        List<Trip> trips =
                tripService.filterByMonth(month);

        return ResponseEntity.ok(trips);
    }

    // 8. Filter Trips By Year

    @GetMapping("/year")
    public ResponseEntity<List<Trip>> filterByYear(
            @RequestParam("year") int year) {

        List<Trip> trips =
                tripService.filterByYear(year);

        return ResponseEntity.ok(trips);
    }

    // 9. Filter Trips By Month And Year

    @GetMapping("/filter")
    public ResponseEntity<List<Trip>>
            filterByMonthAndYear(
                @RequestParam("month") int month,
                @RequestParam("year") int year) {

        List<Trip> trips =
                tripService.filterByMonthAndYear(
                        month, year);

        return ResponseEntity.ok(trips);
    }

    // 10. Get Trips By User ID

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Trip>>
            getTripsByUserId(
                @PathVariable("userId")
                Integer userId) {

        List<Trip> trips =
                tripService.getTripsByUserId(userId);

        return ResponseEntity.ok(trips);
    }
}