package com.bookmytrip.booking.model;

import com.bookmytrip.booking.enums.TransportType;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Transport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Double fare;
    private String name;
    private String number;
    private String category;
    @Enumerated(EnumType.STRING)
    private TransportType type;
}