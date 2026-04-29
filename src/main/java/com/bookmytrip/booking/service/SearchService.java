package com.bookmytrip.booking.service;

import com.bookmytrip.booking.dto.SearchRequest;
import com.bookmytrip.booking.model.Schedule;
import com.bookmytrip.booking.repository.ScheduleRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
public class SearchService {

    private final ScheduleRepository scheduleRepository;

    public SearchService(ScheduleRepository scheduleRepository) {
        this.scheduleRepository = scheduleRepository;
    }

    public List<Schedule> search(SearchRequest request) {

        if (request == null) {
            return Collections.emptyList();
        }

        if (request.getType() == null
                || request.getSource() == null || request.getSource().isBlank()
                || request.getDestination() == null || request.getDestination().isBlank()
                || request.getDate() == null) {
            return Collections.emptyList();
        }

        return scheduleRepository
                .findByTransport_TypeAndRoute_SourceIgnoreCaseAndRoute_DestinationIgnoreCaseAndJourneyDate(
                        request.getType(),
                        request.getSource().trim(),
                        request.getDestination().trim(),
                        request.getDate()
                );
    }

    public List<Schedule> getAvailableSchedulesFromToday() {
        return scheduleRepository.findByJourneyDateGreaterThanEqualOrderByJourneyDateAsc(LocalDate.now());
    }
}