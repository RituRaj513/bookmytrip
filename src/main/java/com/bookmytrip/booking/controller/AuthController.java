package com.bookmytrip.booking.controller;

import com.bookmytrip.booking.model.User;
import com.bookmytrip.booking.repository.UserRepository;
import com.bookmytrip.booking.service.EmailService;
import com.bookmytrip.booking.service.OtpService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final OtpService otpService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository,
                          OtpService otpService,
                          EmailService emailService,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.otpService = otpService;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "common/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage() {
        return "common/reset-password";
    }

    @ResponseBody
    @PostMapping("/send-otp")
    public ResponseEntity<Map<String, String>> sendOtp(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String username = request.get("username");

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email is required"));
        }

        if (userRepository.findByEmail(email).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email already registered"));
        }

        if (username != null && !username.isBlank() && userRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Username already exists"));
        }

        String otp = otpService.generateOtp(email);
        emailService.sendOtp(email, otp);

        return ResponseEntity.ok(Map.of("message", "OTP sent successfully to your email"));
    }

    @ResponseBody
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody Map<String, String> req) {
        String firstName = req.get("firstName");
        String lastName = req.get("lastName");
        String username = req.get("username");
        String email = req.get("email");
        String role = req.get("role");
        String otp = req.get("otp");

        if (firstName == null || firstName.isBlank()
                || lastName == null || lastName.isBlank()
                || username == null || username.isBlank()
                || email == null || email.isBlank()
                || role == null || role.isBlank()
                || otp == null || otp.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "All fields are required"));
        }

        if (!otpService.validateOtp(email, otp)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid or expired OTP"));
        }

        if (userRepository.findByEmail(email).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email already registered"));
        }

        if (userRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Username already exists"));
        }

        String tempPassword = otpService.generateTemporaryPassword();

        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(tempPassword));
        user.setRole(role);
        user.setEnabled(true);

        userRepository.save(user);

        emailService.sendAccountCredentialsMail(
                user.getEmail(),
                user.getUsername(),
                tempPassword
        );

        return ResponseEntity.ok(Map.of(
                "message", "Registration successful. Temporary password and reset link sent to your email."
        ));
    }

    @ResponseBody
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request,
                                                     HttpSession session) {
        String input = request.get("username");
        String password = request.get("password");

        Map<String, Object> response = new HashMap<>();

        if (input == null || input.isBlank() || password == null || password.isBlank()) {
            response.put("success", false);
            response.put("message", "Username/email and password are required");
            return ResponseEntity.badRequest().body(response);
        }

        User user = userRepository.findByUsername(input).orElse(null);
        if (user == null) {
            user = userRepository.findByEmail(input).orElse(null);
        }

        if (user == null) {
            response.put("success", false);
            response.put("message", "User not registered");
            return ResponseEntity.badRequest().body(response);
        }

        if (!user.isEnabled()) {
            response.put("success", false);
            response.put("message", "Account not verified");
            return ResponseEntity.badRequest().body(response);
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            response.put("success", false);
            response.put("message", "Wrong password");
            return ResponseEntity.badRequest().body(response);
        }

        session.setAttribute("loggedInUser", user);
        session.setAttribute("role", user.getRole());
        session.setAttribute("username", user.getUsername());
        session.setAttribute("email", user.getEmail());

        response.put("success", true);
        response.put("message", "Login successful");
        response.put("user", user);
        return ResponseEntity.ok(response);
    }
    @ResponseBody
    @PostMapping("/verify-reset-otp")
    public ResponseEntity<Map<String, String>> verifyResetOtp(@RequestBody Map<String, String> req) {

        String email = req.get("email");
        String otp = req.get("otp");

        if (email == null || email.isBlank()
                || otp == null || otp.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email and OTP are required"));
        }

        boolean isValid = otpService.validateOtp(email, otp);

        if (!isValid) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid or expired OTP"));
        }

        return ResponseEntity.ok(Map.of("message", "OTP verified successfully"));
    }

    @ResponseBody
    @PostMapping("/send-reset-otp")
    public ResponseEntity<Map<String, String>> sendResetOtp(@RequestBody Map<String, String> req) {
        String email = req.get("email");

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email is required"));
        }

        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email not found"));
        }

        String otp = otpService.generateOtp(email);
        emailService.sendResetOtp(email, otp);

        return ResponseEntity.ok(Map.of("message", "Reset OTP sent to your email"));
    }

    @ResponseBody
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody Map<String, String> req) {
        String email = req.get("email");
        String otp = req.get("otp");
        String newPassword = req.get("password");

        if (email == null || email.isBlank()
                || otp == null || otp.isBlank()
                || newPassword == null || newPassword.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email, OTP and new password are required"));
        }

        if (!otpService.validateOtp(email, otp)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid or expired OTP"));
        }

        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "User not found"));
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Password reset successful"));
    }
}