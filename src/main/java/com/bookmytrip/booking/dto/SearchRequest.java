package com.bookmytrip.booking.dto;

import com.bookmytrip.booking.enums.TransportType;

import java.time.LocalDate;

public class SearchRequest {

    private TransportType type;
    private String source;
    private String destination;
    private LocalDate date;

    public SearchRequest() {
    }

    public TransportType getType() {
        return type;
    }

    public void setType(TransportType type) {
        this.type = type;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return "SearchRequest{" +
                "type=" + type +
                ", source='" + source + '\'' +
                ", destination='" + destination + '\'' +
                ", date=" + date +
                '}';
    }
}