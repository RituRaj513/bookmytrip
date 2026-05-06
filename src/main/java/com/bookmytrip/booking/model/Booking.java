package com.bookmytrip.booking.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(
        name = "bookings",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_schedule_seat",
                        columnNames = {"schedule_id", "seat_number"}
                )
        }
)
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String bookingReference;

    private LocalDateTime bookingDate;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "schedule_id")
    private Schedule schedule;

    private String passengerName;

    @Column(name = "seat_number")
    private String seatNumber;

    private Integer seatsBooked;

    private Double amount;

    private String status;
    private String liveStatus;

    private String paymentMode;
    private String paymentStatus;
    private String transactionId;

    private Double refundAmount;

    private LocalDateTime cancelledAt;
    private boolean reviewed = false;

    @PrePersist
    public void prePersist() {
        if (bookingDate == null) {
            bookingDate = LocalDateTime.now();
        }
        if (status == null || status.isBlank()) {
            status = "CONFIRMED";
        }
        if (liveStatus == null || liveStatus.isBlank()) {
            liveStatus = "ON_TIME";
        }
    }
}