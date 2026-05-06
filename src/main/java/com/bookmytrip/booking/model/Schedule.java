package com.bookmytrip.booking.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@Setter
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "route_id")
    private Route route;

    @ManyToOne
    @JoinColumn(name = "transport_id")
    private Transport transport;

    private LocalDate journeyDate;

    private LocalTime departureTime;

    private LocalTime arrivalTime;

    private Double fare;

    // ================= BOARDING & DROPPING =================

    private String boardingPoint;

    private String droppingPoint;

    private LocalTime boardingTime;

    private LocalTime droppingTime;
}