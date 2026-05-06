package com.bookmytrip.booking.service;

import com.bookmytrip.booking.model.Booking;
import com.bookmytrip.booking.model.Route;
import com.bookmytrip.booking.model.Schedule;
import com.bookmytrip.booking.model.Transport;
import com.bookmytrip.booking.model.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AdminService {

    // ================= DASHBOARD =================
    long getTotalUsers();
    long getTotalBookings();
    long getTotalRoutes();
    long getTotalSchedules();

    double getTotalRevenue();
    long getConfirmedBookingsCount();
    long getCancelledBookingsCount();

    // ================= USERS =================
    List<User> getAllUsers();
    User getUserById(Long id);
    User getUserByEmail(String email);
    User getCurrentLoggedInUser(String usernameOrEmail);
    User saveUser(User user);
    void deleteUser(Long id);

    // ================= BOOKINGS =================
    List<Booking> getAllBookings();
    Booking getBookingById(Long id);
    Booking saveBooking(Booking booking);
    void deleteBooking(Long id);
    List<Booking> getBookingsByUser(Long userId);
    List<Booking> getRecentBookings();

    // ================= ROUTES =================
    List<Route> getAllRoutes();
    Route getRouteById(Long id);
    void saveRoute(Route route);
    void deleteRoute(Long id);

    // ================= SCHEDULES =================
    List<Schedule> getAllSchedules();
    Schedule getScheduleById(Long id);
    void saveSchedule(Schedule schedule);
    void deleteSchedule(Long id);

    // ================= TRANSPORTS =================
    List<Transport> getAllTransports();
    Transport getTransportById(Long id);
    void saveTransport(Transport transport);
    void deleteTransport(Long id);

    // ================= ADMIN SETTINGS =================
    void changeAdminPassword(String currentEmail,
                             String oldPassword,
                             String newPassword,
                             String confirmPassword);

    void updateAdminProfile(String currentEmail,
                            String firstName,
                            String lastName,
                            String username,
                            String email,
                            MultipartFile profileImage);
}