package com.bookmytrip.booking.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @PostMapping("/chat")
    public String chat(@RequestBody String message) {

        String msg = message.toLowerCase();

        if (msg.contains("booking") || msg.contains("book")) {
            return "You can book a ticket by searching buses, selecting a schedule, choosing a seat and completing payment.";
        }

        if (msg.contains("cancel")) {
            return "To cancel your ticket, go to My Bookings and click the Cancel button.";
        }

        if (msg.contains("refund")) {
            return "Refund depends on journey date. Future journey gets full refund, same-day cancellation gets partial refund.";
        }

        if (msg.contains("payment")) {
            return "If payment failed but money was deducted, please submit your issue in Help & Support.";
        }

        if (msg.contains("ticket") || msg.contains("email")) {
            return "After successful booking, your ticket details will be sent to your registered email.";
        }

        if (msg.contains("profile")) {
            return "You can update your profile from the Profile section.";
        }

        if (msg.contains("notification")) {
            return "Booking updates, cancellation alerts and support messages appear in Notifications.";
        }

        if (msg.contains("admin")) {
            return "Admin can manage users, routes, buses, schedules, bookings and support requests.";
        }

        return "I can help with booking, cancellation, refund, payment, ticket email, profile and notifications.";
    }
}