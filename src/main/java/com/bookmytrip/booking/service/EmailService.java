package com.bookmytrip.booking.service;

import com.bookmytrip.booking.model.Booking;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // ================= OTP MAIL =================
    public void sendOtp(String toEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("BookMyTrip OTP Verification");

        message.setText(
                "Hello,\n\n" +
                        "Your OTP for BookMyTrip registration is:\n\n" +
                        "👉 " + otp + "\n\n" +
                        "This OTP is valid for 5 minutes.\n\n" +
                        "If you did not request this, ignore this email.\n\n" +
                        "— BookMyTrip Team"
        );

        mailSender.send(message);
    }

    // ================= RESET OTP =================
    public void sendResetOtp(String toEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("BookMyTrip Password Reset OTP");

        message.setText(
                "Hello,\n\n" +
                        "Your OTP to reset password is:\n\n" +
                        "👉 " + otp + "\n\n" +
                        "Valid for 5 minutes.\n\n" +
                        "— BookMyTrip Team"
        );

        mailSender.send(message);
    }

    // ================= TICKET MAIL =================
    public void sendTicketEmail(String toEmail, Booking booking) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("BookMyTrip Ticket Confirmed - " + booking.getBookingReference());

        String busName = "-";
        String route = "-";
        String journeyDate = "-";
        String departureTime = "-";

        if (booking.getSchedule() != null) {

            if (booking.getSchedule().getTransport() != null) {
                busName = booking.getSchedule().getTransport().toString();
            }

            if (booking.getSchedule().getRoute() != null) {
                route = booking.getSchedule().getRoute().getSource()
                        + " to "
                        + booking.getSchedule().getRoute().getDestination();
            }

            if (booking.getSchedule().getJourneyDate() != null) {
                journeyDate = booking.getSchedule().getJourneyDate().toString();
            }

            if (booking.getSchedule().getDepartureTime() != null) {
                departureTime = booking.getSchedule().getDepartureTime().toString();
            }
        }

        message.setText(
                "Hello " + booking.getPassengerName() + ",\n\n" +
                        "🎉 Your ticket has been confirmed!\n\n" +

                        "Booking Reference: " + booking.getBookingReference() + "\n" +
                        "Passenger Name: " + booking.getPassengerName() + "\n" +
                        "Bus: " + busName + "\n" +
                        "Route: " + route + "\n" +
                        "Journey Date: " + journeyDate + "\n" +
                        "Departure Time: " + departureTime + "\n" +
                        "Seat Number: " + booking.getSeatNumber() + "\n" +
                        "Amount: ₹" + booking.getAmount() + "\n" +
                        "Status: " + booking.getStatus() + "\n\n" +

                        "Please reach the boarding point 20 minutes before departure.\n\n" +
                        "Happy Journey 🚍\n" +
                        "— BookMyTrip Team"
        );

        mailSender.send(message);
    }

    // ================= ACCOUNT CREATED MAIL =================
    public void sendAccountCredentialsMail(String toEmail, String username, String tempPassword) {

        String resetLink = frontendUrl + "/auth/reset-password";

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Welcome to BookMyTrip 🚀");

        message.setText(
                "Hello " + username + ",\n\n" +
                        "🎉 Your BookMyTrip account has been created successfully!\n\n" +

                        "🔑 Temporary Login Password:\n" +
                        tempPassword + "\n\n" +

                        "⚠️ IMPORTANT:\n" +
                        "Please reset your password immediately for security.\n\n" +

                        "🔗 Reset Password Link:\n" +
                        resetLink + "\n\n" +

                        "If link is not clickable, copy and paste it in browser.\n\n" +

                        "Happy Journey 🚍✈️🚆\n" +
                        "— BookMyTrip Team"
        );

        mailSender.send(message);
    }
}