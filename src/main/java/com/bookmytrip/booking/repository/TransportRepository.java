package com.bookmytrip.booking.repository;

import com.bookmytrip.booking.model.Transport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransportRepository extends JpaRepository<Transport, Long> {
}