package com.bookmytrip.booking.controller;

import com.bookmytrip.booking.model.Booking;
import com.bookmytrip.booking.service.EmailService;
import com.bookmytrip.booking.model.Notification;
import com.bookmytrip.booking.model.Schedule;
import com.bookmytrip.booking.model.User;
import com.bookmytrip.booking.repository.BookingRepository;
import com.bookmytrip.booking.repository.ScheduleRepository;
import com.bookmytrip.booking.repository.UserRepository;
import com.bookmytrip.booking.service.NotificationService;
import com.bookmytrip.booking.model.Review;
import com.bookmytrip.booking.repository.ReviewRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/user")
public class UserController {

    private final UserRepository userRepository;
    private final ScheduleRepository scheduleRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final ReviewRepository reviewRepository;

    public UserController(UserRepository userRepository,
                          ScheduleRepository scheduleRepository,
                          BookingRepository bookingRepository,
                          PasswordEncoder passwordEncoder,
                          NotificationService notificationService,
                          EmailService emailService,
                          ReviewRepository reviewRepository ){

        this.userRepository = userRepository;
        this.scheduleRepository = scheduleRepository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
        this.emailService = emailService;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, HttpSession session, Model model) {
        if (!loadUser(authentication, session, model)) return "redirect:/login";
        return "user/dashboard";
    }


    @GetMapping("/profile")
    public String profile(Authentication authentication, HttpSession session, Model model) {
        if (!loadUser(authentication, session, model)) return "redirect:/login";
        return "user/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String firstName,
                                @RequestParam String lastName,
                                @RequestParam String username,
                                @RequestParam String email,
                                @RequestParam(required = false) MultipartFile profileImage,
                                Authentication authentication,
                                HttpSession session,
                                Model model) {

        User user = getLoggedInUser(authentication, session);
        if (user == null) return "redirect:/login";

        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUsername(username);
        user.setEmail(email);

        if (profileImage != null && !profileImage.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + profileImage.getOriginalFilename();
            try {
                String uploadDir = "uploads/";
                java.nio.file.Path path = java.nio.file.Paths.get(uploadDir + fileName);
                java.nio.file.Files.createDirectories(path.getParent());
                java.nio.file.Files.write(path, profileImage.getBytes());

                user.setProfileImage("/" + uploadDir + fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        userRepository.save(user);

        model.addAttribute("user", user);
        model.addAttribute("success", "Profile updated successfully");

        return "user/profile";
    }

    @PostMapping("/profile/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 Authentication authentication,
                                 HttpSession session,
                                 Model model) {

        User user = getLoggedInUser(authentication, session);
        if (user == null) return "redirect:/login";

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            model.addAttribute("error", "Old password incorrect");
            model.addAttribute("user", user);
            return "user/profile";
        }

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match");
            model.addAttribute("user", user);
            return "user/profile";
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        model.addAttribute("success", "Password changed successfully");
        model.addAttribute("user", user);

        return "user/profile";
    }

    @GetMapping("/my-bookings")
    public String myBookings(@RequestParam(required = false, defaultValue = "ALL") String filter,
                             Authentication authentication,
                             HttpSession session,
                             Model model) {

        User user = getLoggedInUser(authentication, session);
        if (user == null) return "redirect:/login";

        List<Booking> allBookings = bookingRepository.findByUserOrderByIdDesc(user);

        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        long totalBookings = allBookings.size();

        long todayBookings = allBookings.stream()
                .filter(b -> b.getBookingDate() != null
                        && b.getBookingDate().toLocalDate().isEqual(today))
                .count();

        long completedTrips = allBookings.stream()
                .filter(b -> b.getSchedule() != null
                        && b.getSchedule().getJourneyDate() != null
                        && b.getSchedule().getJourneyDate().isBefore(today))
                .count();

        long tomorrowTrips = allBookings.stream()
                .filter(b -> b.getSchedule() != null
                        && b.getSchedule().getJourneyDate() != null
                        && b.getSchedule().getJourneyDate().isEqual(tomorrow))
                .count();

        long cancelledBookings = allBookings.stream()
                .filter(b -> b.getStatus() != null
                        && b.getStatus().equalsIgnoreCase("CANCELLED"))
                .count();

        List<Booking> bookings = allBookings;

        if ("TODAY".equalsIgnoreCase(filter)) {
            bookings = allBookings.stream()
                    .filter(b -> b.getBookingDate() != null
                            && b.getBookingDate().toLocalDate().isEqual(today))
                    .toList();
        } else if ("COMPLETED".equalsIgnoreCase(filter)) {
            bookings = allBookings.stream()
                    .filter(b -> b.getSchedule() != null
                            && b.getSchedule().getJourneyDate() != null
                            && b.getSchedule().getJourneyDate().isBefore(today))
                    .toList();
        } else if ("TOMORROW".equalsIgnoreCase(filter)) {
            bookings = allBookings.stream()
                    .filter(b -> b.getSchedule() != null
                            && b.getSchedule().getJourneyDate() != null
                            && b.getSchedule().getJourneyDate().isEqual(tomorrow))
                    .toList();
        } else if ("CANCELLED".equalsIgnoreCase(filter)) {
            bookings = allBookings.stream()
                    .filter(b -> b.getStatus() != null
                            && b.getStatus().equalsIgnoreCase("CANCELLED"))
                    .toList();
        }

        model.addAttribute("user", user);
        model.addAttribute("bookings", bookings);
        model.addAttribute("reviewRepository", reviewRepository);
        model.addAttribute("totalBookings", totalBookings);
        model.addAttribute("todayBookings", todayBookings);
        model.addAttribute("completedTrips", completedTrips);
        model.addAttribute("tomorrowTrips", tomorrowTrips);
        model.addAttribute("cancelledBookings", cancelledBookings);
        model.addAttribute("selectedFilter", filter);

        return "user/my-bookings";
    }

    @PostMapping("/my-bookings/cancel/{id}")
    public String cancelBooking(@PathVariable Long id,
                                Authentication authentication,
                                HttpSession session,
                                RedirectAttributes ra) {

        User user = getLoggedInUser(authentication, session);
        if (user == null) return "redirect:/login";

        Booking booking = bookingRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            ra.addFlashAttribute("error", "This ticket is already cancelled.");
            return "redirect:/user/my-bookings";
        }

        if (booking.getSchedule() == null || booking.getSchedule().getJourneyDate() == null) {
            ra.addFlashAttribute("error", "Journey date not found. Unable to cancel ticket.");
            return "redirect:/user/my-bookings";
        }

        LocalDate today = LocalDate.now();
        LocalDate journeyDate = booking.getSchedule().getJourneyDate();

        double refundAmount;

        if (journeyDate.isAfter(today)) {
            refundAmount = booking.getAmount() != null ? booking.getAmount() : 0.0;
        } else if (journeyDate.isEqual(today)) {
            refundAmount = booking.getAmount() != null ? booking.getAmount() * 0.5 : 0.0;
        } else {
            refundAmount = 0.0;
        }

        booking.setStatus("CANCELLED");
        booking.setRefundAmount(refundAmount);
        booking.setCancelledAt(LocalDateTime.now());

        bookingRepository.save(booking);

        notificationService.createNotification(
                user,
                "Your ticket has been cancelled. Refund amount: ₹ " + refundAmount
        );

        ra.addFlashAttribute("success", "Ticket cancelled successfully. Refund amount: ₹ " + refundAmount);
        return "redirect:/user/my-bookings";
    }

    @GetMapping("/notifications")
    public String notifications(Authentication authentication, HttpSession session, Model model) {
        User user = getLoggedInUser(authentication, session);
        if (user == null) return "redirect:/login";

        model.addAttribute("user", user);

        List<Notification> notifications = notificationService.getUserNotifications(user);
        model.addAttribute("notifications", notifications);

        return "user/notifications";
    }

    @GetMapping("/help")
    public String help(Authentication authentication, HttpSession session, Model model) {
        if (!loadUser(authentication, session, model)) return "redirect:/login";
        return "user/help";
    }

    @PostMapping("/help")
    public String submitHelp(@RequestParam String message,
                             Authentication authentication,
                             HttpSession session,
                             Model model) {

        User user = getLoggedInUser(authentication, session);
        if (user == null) return "redirect:/login";

        model.addAttribute("user", user);
        model.addAttribute("success", "Your support request has been submitted successfully.");

        notificationService.createNotification(
                user,
                "Support request submitted: " + message
        );

        return "user/help";
    }

    @PostMapping("/notifications/delete/{id}")
    public String deleteNotification(@PathVariable Long id,
                                     Authentication authentication,
                                     HttpSession session) {

        User user = getLoggedInUser(authentication, session);
        if (user == null) return "redirect:/login";

        Notification notification = notificationService.getNotificationById(id);

        if (notification != null && notification.getUser().getId().equals(user.getId())) {
            notificationService.deleteNotification(id);
        }

        return "redirect:/user/notifications";
    }


    @GetMapping("/payment/{id}")
    public String payment(@PathVariable Long id,
                          @RequestParam String passengerName,
                          @RequestParam String gender,
                          @RequestParam Integer age,
                          @RequestParam(required = false) Double amount,
                          @RequestParam(required = false) String seatPreference,
                          @RequestParam(required = false) String notes,
                          @RequestParam String selectedSeat,
                          Authentication authentication,
                          HttpSession session,
                          Model model) {

        if (!loadUser(authentication, session, model)) return "redirect:/login";

        Schedule schedule = scheduleRepository.findById(id).orElse(null);
        model.addAttribute("schedule", schedule);

        model.addAttribute("passengerName", passengerName);
        model.addAttribute("gender", gender);
        model.addAttribute("age", age);
        model.addAttribute("seatPreference", seatPreference);
        model.addAttribute("notes", notes);
        model.addAttribute("selectedSeat", selectedSeat);
        model.addAttribute("amount", amount != null ? amount : schedule.getFare());

        return "user/payment";
    }

    @PostMapping("/confirm-booking/{id}")
    public String confirmBooking(@PathVariable Long id,
                                 @RequestParam String passengerName,
                                 @RequestParam(required = false) String selectedSeat,
                                 @RequestParam(required = false) Double amount,
                                 @RequestParam String paymentMode,
                                 @RequestParam String paymentStatus,
                                 @RequestParam String transactionId,
                                 Authentication authentication,
                                 HttpSession session,
                                 Model model) {

        User user = getLoggedInUser(authentication, session);
        if (user == null) return "redirect:/login";

        Schedule schedule = scheduleRepository.findById(id).orElse(null);
        if (schedule == null) return "redirect:/";

        if (selectedSeat == null || selectedSeat.isBlank()) {
            model.addAttribute("error", "Please select a seat first.");
            return "redirect:/user/booking-page/" + id;
        }

        boolean seatAlreadyBooked =
                bookingRepository.existsByScheduleIdAndSeatNumberAndStatus(id, selectedSeat, "CONFIRMED");

        if (seatAlreadyBooked) {
            model.addAttribute("error", "This seat is already booked. Please select another seat.");
            return "redirect:/user/booking-page/" + id;
        }

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setSchedule(schedule);
        booking.setPassengerName(passengerName);
        booking.setSeatNumber(selectedSeat);
        booking.setSeatsBooked(1);
        booking.setAmount(amount != null ? amount : schedule.getFare());
        booking.setStatus("CONFIRMED");
        booking.setPaymentMode(paymentMode);
        booking.setPaymentStatus(paymentStatus);
        booking.setTransactionId(transactionId);
        booking.setBookingReference("BMT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        bookingRepository.save(booking);
        emailService.sendTicketEmail(user.getEmail(), booking);

        notificationService.createNotification(
                user,
                "Your booking is confirmed. Booking Reference: " + booking.getBookingReference()
        );

        model.addAttribute("user", user);
        model.addAttribute("booking", booking);

        return "user/booking-success";
    }

    @GetMapping("/booking-page/{id}")
    public String bookingPage(@PathVariable Long id,
                              Authentication authentication,
                              HttpSession session,
                              Model model) {

        if (!loadUser(authentication, session, model)) return "redirect:/login";

        Schedule schedule = scheduleRepository.findById(id).orElse(null);
        model.addAttribute("schedule", schedule);

        List<Booking> confirmedBookings =
                bookingRepository.findByScheduleIdAndStatus(id, "CONFIRMED");

        List<String> bookedSeats = confirmedBookings.stream()
                .map(Booking::getSeatNumber)
                .toList();

        model.addAttribute("bookedSeats", bookedSeats);

        return "user/booking-page";
    }

    @GetMapping("/booking-success")
    public String bookingSuccess(Authentication authentication, HttpSession session, Model model) {
        if (!loadUser(authentication, session, model)) return "redirect:/login";
        return "user/booking-success";
    }

    @GetMapping("/transport-details/{id}")
    public String transportDetails(@PathVariable Long id,
                                   Authentication authentication,
                                   HttpSession session,
                                   Model model) {

        if (!loadUser(authentication, session, model)) return "redirect:/login";

        Schedule schedule = scheduleRepository.findById(id).orElse(null);
        model.addAttribute("schedule", schedule);

        return "user/transport-details";
    }
// ================= ADD REVIEW PAGE =================

    @GetMapping("/review/{bookingId}")
    public String reviewPage(@PathVariable Long bookingId,
                             Authentication authentication,
                             HttpSession session,
                             Model model) {

        User user = getLoggedInUser(authentication, session);
        if (user == null) return "redirect:/login";

        Booking booking = bookingRepository.findByIdAndUser(bookingId, user)
                .orElse(null);

        if (booking == null) {
            return "redirect:/user/my-bookings";
        }

        if (booking.isReviewed()) {
            return "redirect:/user/my-bookings";
        }

        model.addAttribute("booking", booking);
        model.addAttribute("review", new Review());

        return "user/review-form";
    }

// ================= SAVE REVIEW =================

    @PostMapping("/review/save/{bookingId}")
    public String saveReview(@PathVariable Long bookingId,
                             @RequestParam int rating,
                             @RequestParam String comment,
                             Authentication authentication,
                             HttpSession session,
                             RedirectAttributes ra) {

        User user = getLoggedInUser(authentication, session);
        if (user == null) return "redirect:/login";

        Booking booking = bookingRepository.findByIdAndUser(bookingId, user)
                .orElse(null);

        if (booking == null) {
            return "redirect:/user/my-bookings";
        }

        if (booking.isReviewed()) {
            ra.addFlashAttribute("error", "Review already submitted.");
            return "redirect:/user/my-bookings";
        }

        Review review = new Review();
        review.setUser(user);
        review.setBooking(booking);
        review.setRating(rating);
        review.setComment(comment);

        reviewRepository.save(review);

        booking.setReviewed(true);
        bookingRepository.save(booking);

        ra.addFlashAttribute("success", "Review submitted successfully.");

        return "redirect:/user/my-bookings";
    }



    private User getLoggedInUser(Authentication authentication, HttpSession session) {
        String loginValue = null;

        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {
            loginValue = authentication.getName();
        }

        if ((loginValue == null || loginValue.isBlank()) && session.getAttribute("email") != null) {
            loginValue = session.getAttribute("email").toString();
        }

        if (loginValue == null || loginValue.isBlank()) {
            return null;
        }

        User user = userRepository.findByEmail(loginValue).orElse(null);
        if (user == null) {
            user = userRepository.findByUsername(loginValue).orElse(null);
        }

        return user;
    }

    private boolean loadUser(Authentication authentication, HttpSession session, Model model) {
        User user = getLoggedInUser(authentication, session);

        if (user == null) {
            session.invalidate();
            return false;
        }

        session.setAttribute("email", user.getEmail());
        session.setAttribute("username", user.getUsername());
        session.setAttribute("role", user.getRole());

        model.addAttribute("user", user);
        return true;
    }
}