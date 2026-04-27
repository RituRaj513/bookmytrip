package com.bookmytrip.booking.repository;

import com.bookmytrip.booking.model.Booking;
import com.bookmytrip.booking.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserOrderByIdDesc(User user);

    Optional<Booking> findByIdAndUser(Long id, User user);

    List<Booking> findByScheduleIdAndStatus(Long scheduleId, String status);

    boolean existsByScheduleIdAndSeatNumberAndStatus(Long scheduleId, String seatNumber, String status);

    List<Booking> findByScheduleId(Long scheduleId);

    boolean existsByScheduleIdAndSeatNumber(Long scheduleId, String seatNumber);

    boolean existsByUserId(Long userId);

    void deleteByUserId(Long userId);
}