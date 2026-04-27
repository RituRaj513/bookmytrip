package com.bookmytrip.booking.repository;

import com.bookmytrip.booking.model.Route;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteRepository extends JpaRepository<Route, Long> {
}