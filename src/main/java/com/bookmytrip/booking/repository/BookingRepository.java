package com.bookmytrip.booking.repository;

import com.bookmytrip.booking.model.Booking;
import com.bookmytrip.booking.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserOrderByIdDesc(User user);

    boolean existsByUserId(Long userId);

    @Modifying
    void deleteByUserId(Long userId);

    Optional<Booking> findByIdAndUser(Long id, User user);
}