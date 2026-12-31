package com.travelplanner.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.travelplanner.entity.Trip;

public interface TripRepository
        extends JpaRepository<Trip, Integer> {

    // Search trips by destination
    List<Trip> findByDestinationContainingIgnoreCase(
            String destination);

    // Find all trips belonging to a user
    List<Trip> findByUser_UserId(Integer userId);

    // Filter trips by month
    @Query("SELECT t FROM Trip t " +
           "WHERE MONTH(t.startDate) = :month")
    List<Trip> findByMonth(
            @Param("month") int month);

    // Filter trips by year
    @Query("SELECT t FROM Trip t " +
           "WHERE YEAR(t.startDate) = :year")
    List<Trip> findByYear(
            @Param("year") int year);

    // Filter trips by month and year
    @Query("SELECT t FROM Trip t " +
           "WHERE MONTH(t.startDate) = :month " +
           "AND YEAR(t.startDate) = :year")
    List<Trip> findByMonthAndYear(
            @Param("month") int month,
            @Param("year") int year);

}