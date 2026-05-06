package com.bookmytrip.booking.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ================= USER =================
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // ================= BOOKING =================
    @OneToOne
    @JoinColumn(name = "booking_id")
    private Booking booking;

    // ================= REVIEW =================
    private int rating;

    @Column(length = 1000)
    private String comment;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}