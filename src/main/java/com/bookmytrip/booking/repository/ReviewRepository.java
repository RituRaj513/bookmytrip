package com.bookmytrip.booking.repository;

import com.bookmytrip.booking.model.Booking;
import com.bookmytrip.booking.model.Review;
import com.bookmytrip.booking.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByBooking(Booking booking);

    Optional<Review> findByBooking(Booking booking);

    List<Review> findByUserOrderByIdDesc(User user);
}