package com.travelplanner.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.travelplanner.entity.Trip;
import com.travelplanner.entity.User;
import com.travelplanner.repository.TripRepository;

@Service
@Transactional(readOnly = true)
public class TripService {

    private final TripRepository tripRepository;

    private final UserService userService;

    // Constructor Dependency Injection
    public TripService(TripRepository tripRepository,
                       UserService userService) {

        this.tripRepository = tripRepository;
        this.userService = userService;
    }

    // 1. Create Trip
    @Transactional
    public Trip createTrip(Integer userId, Trip trip) {

        User user = userService.getUserById(userId);

        validateTrip(trip);

        Trip newTrip = new Trip();

        newTrip.setSource(trip.getSource().trim());
        newTrip.setDestination(trip.getDestination().trim());
        newTrip.setStartDate(trip.getStartDate());
        newTrip.setEndDate(trip.getEndDate());
        newTrip.setBudget(trip.getBudget());
        newTrip.setDescription(trip.getDescription());

        newTrip.setUser(user);

        return tripRepository.save(newTrip);
    }

    // 2. View All Trips
    public List<Trip> getAllTrips() {

        return tripRepository.findAll();
    }

    // 3. View Trip By ID
    public Trip getTripById(Integer tripId) {

        return tripRepository.findById(tripId)
                .orElseThrow(() ->
                    new NoSuchElementException(
                        "Trip not found with ID: " + tripId
                    )
                );
    }

    // 4. Update Trip
    @Transactional
    public Trip updateTrip(Integer tripId, Trip trip) {

        Trip existingTrip = getTripById(tripId);

        validateTrip(trip);

        existingTrip.setSource(trip.getSource().trim());

        existingTrip.setDestination(
                trip.getDestination().trim());

        existingTrip.setStartDate(trip.getStartDate());

        existingTrip.setEndDate(trip.getEndDate());

        existingTrip.setBudget(trip.getBudget());

        existingTrip.setDescription(
                trip.getDescription());

        return tripRepository.save(existingTrip);
    }

    // 5. Delete Trip
    @Transactional
    public void deleteTrip(Integer tripId) {

        Trip existingTrip = getTripById(tripId);

        tripRepository.delete(existingTrip);
    }

    // 6. Search By Destination
    public List<Trip> searchByDestination(
            String destination) {

        if (destination == null ||
                destination.isBlank()) {

            throw new IllegalArgumentException(
                    "Destination is required");
        }

        return tripRepository
                .findByDestinationContainingIgnoreCase(
                        destination.trim());
    }

    // 7. Filter By Month
    public List<Trip> filterByMonth(int month) {

        validateMonth(month);

        return tripRepository.findByMonth(month);
    }

    // 8. Filter By Year
    public List<Trip> filterByYear(int year) {

        validateYear(year);

        return tripRepository.findByYear(year);
    }

    // 9. Filter By Month And Year
    public List<Trip> filterByMonthAndYear(
            int month, int year) {

        validateMonth(month);

        validateYear(year);

        return tripRepository.findByMonthAndYear(
                month, year);
    }

    // 10. Get Trips By User ID
    public List<Trip> getTripsByUserId(
            Integer userId) {

        userService.getUserById(userId);

        return tripRepository.findByUser_UserId(
                userId);
    }

    // 11. Validate Trip Details
    private void validateTrip(Trip trip) {

        if (trip.getSource() == null ||
                trip.getSource().isBlank()) {

            throw new IllegalArgumentException(
                    "Source is required");
        }

        if (trip.getDestination() == null ||
                trip.getDestination().isBlank()) {

            throw new IllegalArgumentException(
                    "Destination is required");
        }

        if (trip.getStartDate() == null ||
                trip.getEndDate() == null) {

            throw new IllegalArgumentException(
                    "Start date and end date are required");
        }

        if (trip.getEndDate()
                .isBefore(trip.getStartDate())) {

            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        if (trip.getBudget() == null ||
                trip.getBudget()
                    .compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Budget must be zero or positive");
        }
    }

    // 12. Validate Month
    private void validateMonth(int month) {

        if (month < 1 || month > 12) {

            throw new IllegalArgumentException(
                    "Month must be between 1 and 12");
        }
    }

    // 13. Validate Year
    private void validateYear(int year) {

        if (year < 1000 || year > 9999) {

            throw new IllegalArgumentException(
                    "Invalid year");
        }
    }
}