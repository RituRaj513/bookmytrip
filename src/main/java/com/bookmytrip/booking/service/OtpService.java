package com.bookmytrip.booking.service;

import com.bookmytrip.booking.model.Otp;
import com.bookmytrip.booking.repository.OtpRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class OtpService {

    private final OtpRepository otpRepository;

    public OtpService(OtpRepository otpRepository) {
        this.otpRepository = otpRepository;
    }

    @Transactional   // 🔥 VERY IMPORTANT (FIX)
    public String generateOtp(String email) {

        String otp = String.valueOf(new Random().nextInt(900000) + 100000);

        // 🔥 OLD OTP DELETE
        otpRepository.deleteByEmail(email);

        Otp otpEntity = new Otp();
        otpEntity.setEmail(email);
        otpEntity.setOtp(otp);
        otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        otpRepository.save(otpEntity);

        return otp;
    }

    public boolean validateOtp(String email, String otp) {
        return otpRepository.findByEmail(email)
                .filter(o -> o.getOtp().equals(otp))
                .filter(o -> o.getExpiryTime().isAfter(LocalDateTime.now()))
                .isPresent();
    }

    public String generateTemporaryPassword() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789@#";
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < 10; i++) {
            int index = new Random().nextInt(chars.length());
            sb.append(chars.charAt(index));
        }

        return sb.toString();
    }
}