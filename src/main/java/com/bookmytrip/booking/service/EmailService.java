package com.bookmytrip.booking.service;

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