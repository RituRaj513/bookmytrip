package com.bookmytrip.booking;

import com.bookmytrip.booking.enums.TransportType;
import com.bookmytrip.booking.model.Route;
import com.bookmytrip.booking.model.Schedule;
import com.bookmytrip.booking.model.Transport;
import com.bookmytrip.booking.repository.RouteRepository;
import com.bookmytrip.booking.repository.ScheduleRepository;
import com.bookmytrip.booking.repository.TransportRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DataLoader implements CommandLineRunner {

    private final TransportRepository transportRepository;
    private final RouteRepository routeRepository;
    private final ScheduleRepository scheduleRepository;

    public DataLoader(TransportRepository transportRepository,
                      RouteRepository routeRepository,
                      ScheduleRepository scheduleRepository) {
        this.transportRepository = transportRepository;
        this.routeRepository = routeRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @Override
    public void run(String... args) {

        if (transportRepository.count() > 0) return;

        // BUS
        Transport bus = new Transport();
        bus.setType(TransportType.BUS);
        bus.setName("Volvo Express");
        bus.setNumber("BUS101");
        bus.setCategory("AC Sleeper");
        transportRepository.save(bus);

        // TRAIN
        Transport train = new Transport();
        train.setType(TransportType.TRAIN);
        train.setName("Rajdhani Express");
        train.setNumber("TR201");
        train.setCategory("3A");
        transportRepository.save(train);

        // FLIGHT
        Transport flight = new Transport();
        flight.setType(TransportType.FLIGHT);
        flight.setName("IndiGo");
        flight.setNumber("6E202");
        flight.setCategory("Economy");
        transportRepository.save(flight);

        // ROUTES
        Route r1 = new Route();
        r1.setSource("Delhi");
        r1.setDestination("Jaipur");
        routeRepository.save(r1);

        Route r2 = new Route();
        r2.setSource("Delhi");
        r2.setDestination("Mumbai");
        routeRepository.save(r2);

        // SCHEDULE 1
        Schedule s1 = new Schedule();
        s1.setTransport(bus);
        s1.setRoute(r1);
        s1.setJourneyDate(LocalDate.now().plusDays(1));
        s1.setDepartureTime(LocalTime.of(22, 0));
        s1.setArrivalTime(LocalTime.of(5, 30));
        s1.setFare(899.0);
        scheduleRepository.save(s1);

        // SCHEDULE 2
        Schedule s2 = new Schedule();
        s2.setTransport(train);
        s2.setRoute(r2);
        s2.setJourneyDate(LocalDate.now().plusDays(1));
        s2.setDepartureTime(LocalTime.of(18, 0));
        s2.setArrivalTime(LocalTime.of(8, 0));
        s2.setFare(1450.0);
        scheduleRepository.save(s2);

        // SCHEDULE 3
        Schedule s3 = new Schedule();
        s3.setTransport(flight);
        s3.setRoute(r2);
        s3.setJourneyDate(LocalDate.now().plusDays(1));
        s3.setDepartureTime(LocalTime.of(9, 15));
        s3.setArrivalTime(LocalTime.of(11, 25));
        s3.setFare(4200.0);
        scheduleRepository.save(s3);
    }
}