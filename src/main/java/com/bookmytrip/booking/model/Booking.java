package com.bookmytrip.booking.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Booking reference like BMT-1001
    @Column(unique = true)
    private String bookingReference;

    // Booking date/time
    private LocalDateTime bookingDate;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "schedule_id")
    private Schedule schedule;

    private String passengerName;

    // Selected seat like A1, B2
    private String seatNumber;

    // Total booked seats
    private Integer seatsBooked;

    // Total amount
    private Double amount;

    // CONFIRMED / CANCELLED / PENDING
    private String status;

    // Refund amount after cancellation
    private Double refundAmount;

    // Cancellation date/time
    private LocalDateTime cancelledAt;

    @PrePersist
    public void prePersist() {
        if (bookingDate == null) {
            bookingDate = LocalDateTime.now();
        }
        if (status == null || status.isBlank()) {
            status = "CONFIRMED";
        }
    }
}