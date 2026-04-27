package com.bookmytrip.booking.repository;

import com.bookmytrip.booking.model.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.Optional;

public interface OtpRepository extends JpaRepository<Otp, Long> {

    Optional<Otp> findByEmail(String email);

    @Modifying   // 🔥 VERY IMPORTANT (FIX)
    void deleteByEmail(String email);
}