package com.bookmytrip.booking.repository;

import com.bookmytrip.booking.enums.TransportType;
import com.bookmytrip.booking.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    List<Schedule> findByTransport_TypeAndRoute_SourceIgnoreCaseAndRoute_DestinationIgnoreCaseAndJourneyDate(
            TransportType type,
            String source,
            String destination,
            LocalDate journeyDate
    );

    List<Schedule> findByJourneyDateGreaterThanEqualOrderByJourneyDateAsc(LocalDate journeyDate);

    List<Schedule> findByTransport_TypeOrderByJourneyDateAsc(TransportType type);

    List<Schedule> findAllByOrderByJourneyDateAsc();
}