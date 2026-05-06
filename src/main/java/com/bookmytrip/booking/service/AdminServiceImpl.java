package com.bookmytrip.booking.service;

import com.bookmytrip.booking.model.Booking;
import com.bookmytrip.booking.model.Route;
import com.bookmytrip.booking.model.Schedule;
import com.bookmytrip.booking.model.Transport;
import com.bookmytrip.booking.model.User;
import com.bookmytrip.booking.repository.BookingRepository;
import com.bookmytrip.booking.repository.RouteRepository;
import com.bookmytrip.booking.repository.ScheduleRepository;
import com.bookmytrip.booking.repository.TransportRepository;
import com.bookmytrip.booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final RouteRepository routeRepository;
    private final ScheduleRepository scheduleRepository;
    private final TransportRepository transportRepository;
    private final PasswordEncoder passwordEncoder;

    // ================= DASHBOARD =================

    @Override
    public long getTotalUsers() {
        return userRepository.count();
    }

    @Override
    public long getTotalBookings() {
        return bookingRepository.count();
    }

    @Override
    public long getTotalRoutes() {
        return routeRepository.count();
    }

    @Override
    public long getTotalSchedules() {
        return scheduleRepository.count();
    }

    @Override
    public double getTotalRevenue() {
        return bookingRepository.findAll()
                .stream()
                .filter(b -> b.getAmount() != null)
                .mapToDouble(Booking::getAmount)
                .sum();
    }

    @Override
    public long getConfirmedBookingsCount() {
        return bookingRepository.findAll()
                .stream()
                .filter(b -> b.getStatus() != null && b.getStatus().equalsIgnoreCase("CONFIRMED"))
                .count();
    }

    @Override
    public long getCancelledBookingsCount() {
        return bookingRepository.findAll()
                .stream()
                .filter(b -> b.getStatus() != null && b.getStatus().equalsIgnoreCase("CANCELLED"))
                .count();
    }

    // ================= USERS =================

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }
    @Override
    public User getCurrentLoggedInUser(String usernameOrEmail) {
        return userRepository.findByEmail(usernameOrEmail)
                .orElseGet(() -> userRepository.findByUsername(usernameOrEmail)
                        .orElseThrow(() -> new RuntimeException("Logged in user not found: " + usernameOrEmail)));
    }

    @Override
    public User saveUser(User user) {

        if (user.getId() != null) {

            User existingUser = userRepository.findById(user.getId())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            existingUser.setFirstName(user.getFirstName());
            existingUser.setLastName(user.getLastName());
            existingUser.setUsername(user.getUsername());
            existingUser.setEmail(user.getEmail());
            existingUser.setRole(user.getRole());
            existingUser.setEnabled(user.isEnabled());


            existingUser.setAdminPanelPermission(user.getAdminPanelPermission());
            existingUser.setUsersPermission(user.getUsersPermission());
            existingUser.setBookingsPermission(user.getBookingsPermission());
            existingUser.setRoutesPermission(user.getRoutesPermission());
            existingUser.setTransportsPermission(user.getTransportsPermission());
            existingUser.setSchedulesPermission(user.getSchedulesPermission());
            existingUser.setCanManageAdmins(user.isCanManageAdmins());
            existingUser.setCanManageSelf(user.isCanManageSelf());

            // ✅ password only if changed
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
            }

            return userRepository.save(existingUser);

        } else {

            // new user
            user.setPassword(passwordEncoder.encode(user.getPassword()));

            return userRepository.save(user);
        }
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (bookingRepository.existsByUserId(id)) {
            bookingRepository.deleteByUserId(id);
        }

        userRepository.delete(user);
    }
    // ================= BOOKINGS =================

    @Override
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Override
    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }

    @Override
    public Booking saveBooking(Booking booking) {
        return bookingRepository.save(booking);
    }

    @Override
    public void deleteBooking(Long id) {
        bookingRepository.deleteById(id);
    }


    @Override
    public List<Booking> getBookingsByUser(Long userId) {
        return bookingRepository.findAll()
                .stream()
                .filter(b -> b.getUser() != null && b.getUser().getId().equals(userId))
                .toList();
    }

    @Override
    public List<Booking> getRecentBookings() {
        return bookingRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Booking::getId).reversed())
                .limit(5)
                .toList();
    }

    // ================= ROUTES =================

    @Override
    public List<Route> getAllRoutes() {
        return routeRepository.findAll();
    }

    @Override
    public Route getRouteById(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Route not found"));
    }

    @Override
    public void saveRoute(Route route) {
        routeRepository.save(route);
    }

    @Override
    public void deleteRoute(Long id) {
        boolean hasSchedules = scheduleRepository.findAll()
                .stream()
                .anyMatch(s -> s.getRoute() != null && s.getRoute().getId().equals(id));

        if (hasSchedules) {
            throw new RuntimeException("This route cannot be deleted because schedules are linked to it.");
        }

        routeRepository.deleteById(id);
    }
    // ================= SCHEDULES =================

    @Override
    public List<Schedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    @Override
    public Schedule getScheduleById(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
    }

    @Override
    public void saveSchedule(Schedule schedule) {
        scheduleRepository.save(schedule);
    }

    @Override
    public void deleteSchedule(Long id) {
        scheduleRepository.deleteById(id);
    }

    // ================= TRANSPORTS =================

    @Override
    public List<Transport> getAllTransports() {
        return transportRepository.findAll();
    }

    @Override
    public Transport getTransportById(Long id) {
        return transportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transport not found"));
    }

    @Override
    public void saveTransport(Transport transport) {
        transportRepository.save(transport);
    }

    @Override
    public void deleteTransport(Long id) {
        transportRepository.deleteById(id);
    }

    // ================= ADMIN SETTINGS =================

    @Override
    public void changeAdminPassword(String currentEmail,
                                    String oldPassword,
                                    String newPassword,
                                    String confirmPassword) {

        User admin = getCurrentLoggedInUser(currentEmail);

        if (!passwordEncoder.matches(oldPassword, admin.getPassword())) {
            throw new RuntimeException("Old password is incorrect.");
        }

        if (!newPassword.equals(confirmPassword)) {
            throw new RuntimeException("New password and confirm password do not match.");
        }

        if (newPassword.length() < 6) {
            throw new RuntimeException("New password must be at least 6 characters.");
        }

        admin.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(admin);
    }

    @Override
    public void updateAdminProfile(String currentEmail,
                                   String firstName,
                                   String lastName,
                                   String username,
                                   String email,
                                   MultipartFile profileImage) {

        User admin = getCurrentLoggedInUser(currentEmail);

        admin.setFirstName(firstName);
        admin.setLastName(lastName);
        admin.setUsername(username);
        admin.setEmail(email);

        if (profileImage != null && !profileImage.isEmpty()) {
            try {
                String uploadDir = System.getProperty("user.dir") + "/uploads/profile/";

                File dir = new File(uploadDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }

                String originalName = profileImage.getOriginalFilename();
                String extension = "";

                if (originalName != null && originalName.contains(".")) {
                    extension = originalName.substring(originalName.lastIndexOf("."));
                }

                String fileName = System.currentTimeMillis() + extension;

                File dest = new File(uploadDir + fileName);

                profileImage.transferTo(dest);

                admin.setProfileImage("/uploads/profile/" + fileName);

            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("Failed to upload profile image: " + e.getMessage());
            }
        }

        userRepository.save(admin);
    }
}