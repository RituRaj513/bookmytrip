package com.bookmytrip.booking.controller;

import com.bookmytrip.booking.model.Route;
import com.bookmytrip.booking.model.Schedule;
import com.bookmytrip.booking.model.Transport;
import com.bookmytrip.booking.model.User;
import com.bookmytrip.booking.service.AdminService;
import com.bookmytrip.booking.model.Booking;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", adminService.getTotalUsers());
        model.addAttribute("totalBookings", adminService.getTotalBookings());
        model.addAttribute("totalRoutes", adminService.getTotalRoutes());
        model.addAttribute("totalSchedules", adminService.getTotalSchedules());
        model.addAttribute("recentBookings", adminService.getRecentBookings());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", adminService.getAllUsers());
        return "admin/users";
    }

    @GetMapping("/users/{id}")
    public String userDetails(@PathVariable Long id, Model model) {
        model.addAttribute("user", adminService.getUserById(id));
        model.addAttribute("bookings", adminService.getBookingsByUser(id));
        return "admin/user-details";
    }

    @GetMapping("/users/edit/{id}")
    public String editUserForm(@PathVariable Long id, Model model) {
        model.addAttribute("user", adminService.getUserById(id));
        return "admin/user-form";
    }
    @GetMapping("/users/new")
    public String newUserForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/user-form";
    }

    @PostMapping("/users/update")
    public String updateUser(@ModelAttribute User user, RedirectAttributes ra) {
        try {
            adminService.saveUser(user);
            ra.addFlashAttribute("success", "User updated successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "User update failed: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            User user = adminService.getUserById(id);

            if (user.getEmail() != null && user.getEmail().equals(principal.getName())) {
                ra.addFlashAttribute("error", "You cannot delete your own account while logged in.");
                return "redirect:/admin/users";
            }

            adminService.deleteUser(id);
            ra.addFlashAttribute("success", "User deleted successfully.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Unable to delete user.");
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/bookings")
    public String bookings(Model model) {
        List<Booking> bookings = adminService.getAllBookings();

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        long confirmedCount = bookings.stream()
                .filter(b -> b.getStatus() != null && b.getStatus().equalsIgnoreCase("CONFIRMED"))
                .count();

        long cancelledCount = bookings.stream()
                .filter(b -> b.getStatus() != null && b.getStatus().equalsIgnoreCase("CANCELLED"))
                .count();

        long todayBookings = bookings.stream()
                .filter(b -> b.getBookingDate() != null && b.getBookingDate().toLocalDate().isEqual(today))
                .count();

        long yesterdayBookings = bookings.stream()
                .filter(b -> b.getBookingDate() != null && b.getBookingDate().toLocalDate().isEqual(yesterday))
                .count();

        model.addAttribute("bookings", bookings);
        model.addAttribute("totalBookings", bookings.size());
        model.addAttribute("confirmedCount", confirmedCount);
        model.addAttribute("cancelledCount", cancelledCount);
        model.addAttribute("todayBookings", todayBookings);
        model.addAttribute("yesterdayBookings", yesterdayBookings);

        return "admin/bookings";
    }
    @GetMapping("/bookings/{id}")
    public String bookingDetails(@PathVariable Long id, Model model) {
        model.addAttribute("booking", adminService.getBookingById(id));
        return "admin/booking-details";
    }

    @GetMapping("/bookings/delete/{id}")
    public String deleteBooking(@PathVariable Long id, RedirectAttributes ra) {
        adminService.deleteBooking(id);
        ra.addFlashAttribute("success", "Booking deleted successfully.");
        return "redirect:/admin/bookings";
    }

    @GetMapping("/routes")
    public String routes(Model model) {
        model.addAttribute("routes", adminService.getAllRoutes());
        return "admin/routes";
    }

    @GetMapping("/routes/new")
    public String newRouteForm(Model model) {
        model.addAttribute("route", new Route());
        return "admin/route-form";
    }

    @PostMapping("/routes/save")
    public String saveRoute(@ModelAttribute Route route, RedirectAttributes ra) {
        adminService.saveRoute(route);
        ra.addFlashAttribute("success", "Route saved successfully.");
        return "redirect:/admin/routes";
    }

    @GetMapping("/routes/edit/{id}")
    public String editRouteForm(@PathVariable Long id, Model model) {
        model.addAttribute("route", adminService.getRouteById(id));
        return "admin/route-form";
    }

    @GetMapping("/routes/delete/{id}")
    public String deleteRoute(@PathVariable Long id, RedirectAttributes ra) {
        try {
            adminService.deleteRoute(id);
            ra.addFlashAttribute("success", "Route deleted successfully.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Unable to delete route.");
        }
        return "redirect:/admin/routes";
    }

    @GetMapping("/transports")
    public String transports(@RequestParam(required = false) String type, Model model) {

        List<Transport> transports;

        if (type != null && !type.isBlank()) {
            transports = adminService.getAllTransports().stream()
                    .filter(t -> t.getType() != null &&
                            t.getType().name().equalsIgnoreCase(type))
                    .toList();
        } else {
            transports = adminService.getAllTransports();
        }

        model.addAttribute("transports", transports);
        model.addAttribute("selectedType", type);

        return "admin/transports";
    }

    @GetMapping("/transports/new")
    public String newTransportForm(Model model) {
        model.addAttribute("transport", new Transport());
        model.addAttribute("routes", adminService.getAllRoutes());
        return "admin/transport-form";
    }

    @PostMapping("/transports/save")
    public String saveTransport(@ModelAttribute Transport transport, RedirectAttributes ra) {
        adminService.saveTransport(transport);
        ra.addFlashAttribute("success", "Transport saved successfully.");
        return "redirect:/admin/transports";
    }

    @GetMapping("/transports/edit/{id}")
    public String editTransportForm(@PathVariable Long id, Model model) {
        model.addAttribute("transport", adminService.getTransportById(id));
        model.addAttribute("routes", adminService.getAllRoutes());
        return "admin/transport-form";
    }

    @GetMapping("/transports/delete/{id}")
    public String deleteTransport(@PathVariable Long id, RedirectAttributes ra) {
        adminService.deleteTransport(id);
        ra.addFlashAttribute("success", "Transport deleted successfully.");
        return "redirect:/admin/transports";
    }

    @GetMapping("/schedules")
    public String schedules(@RequestParam(required = false) String type, Model model) {

        List<Schedule> schedules;

        if (type != null && !type.isBlank()) {
            schedules = adminService.getAllSchedules().stream()
                    .filter(s -> s.getTransport() != null &&
                            s.getTransport().getType() != null &&
                            s.getTransport().getType().name().equalsIgnoreCase(type))
                    .sorted((a, b) -> a.getJourneyDate().compareTo(b.getJourneyDate()))
                    .toList();
        } else {
            schedules = adminService.getAllSchedules().stream()
                    .sorted((a, b) -> a.getJourneyDate().compareTo(b.getJourneyDate()))
                    .toList();
        }

        model.addAttribute("schedules", schedules);
        model.addAttribute("selectedType", type);

        return "admin/schedules";
    }

    @GetMapping("/schedules/new")
    public String newScheduleForm(Model model) {
        model.addAttribute("schedule", new Schedule());
        model.addAttribute("routes", adminService.getAllRoutes());
        model.addAttribute("transports", adminService.getAllTransports());
        return "admin/schedule-form";
    }

    @GetMapping("/schedules/edit/{id}")
    public String editScheduleForm(@PathVariable Long id, Model model) {
        model.addAttribute("schedule", adminService.getScheduleById(id));
        model.addAttribute("routes", adminService.getAllRoutes());
        model.addAttribute("transports", adminService.getAllTransports());
        return "admin/schedule-form";
    }

    @PostMapping("/schedules/save")
    public String saveSchedule(@ModelAttribute Schedule schedule, RedirectAttributes ra) {
        adminService.saveSchedule(schedule);
        ra.addFlashAttribute("success", "Schedule saved successfully.");
        return "redirect:/admin/schedules";
    }

    @GetMapping("/schedules/delete/{id}")
    public String deleteSchedule(@PathVariable Long id, RedirectAttributes ra) {
        adminService.deleteSchedule(id);
        ra.addFlashAttribute("success", "Schedule deleted successfully.");
        return "redirect:/admin/schedules";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute("totalUsers", adminService.getTotalUsers());
        model.addAttribute("totalBookings", adminService.getTotalBookings());
        model.addAttribute("totalRoutes", adminService.getTotalRoutes());
        model.addAttribute("totalSchedules", adminService.getTotalSchedules());
        model.addAttribute("totalRevenue", adminService.getTotalRevenue());
        model.addAttribute("confirmedBookings", adminService.getConfirmedBookingsCount());
        model.addAttribute("cancelledBookings", adminService.getCancelledBookingsCount());
        return "admin/reports";
    }

    @GetMapping("/post-login")
    public String postLogin(org.springframework.security.core.Authentication authentication) {

        boolean hasAdminAccess = authentication.getAuthorities().stream()
                .anyMatch(a ->
                        a.getAuthority().equals("ADMIN") ||
                                a.getAuthority().equals("ADMIN_PANEL") ||
                                a.getAuthority().equals("MANAGE_USERS") ||
                                a.getAuthority().equals("MANAGE_BOOKINGS") ||
                                a.getAuthority().equals("MANAGE_ROUTES") ||
                                a.getAuthority().equals("MANAGE_TRANSPORTS") ||
                                a.getAuthority().equals("MANAGE_SCHEDULES")
                );

        if (hasAdminAccess) {
            return "redirect:/admin/dashboard";
        }

        return "redirect:/user/dashboard";
    }

    @GetMapping("/settings")
    public String settings(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        User user = adminService.getCurrentLoggedInUser(principal.getName());
        model.addAttribute("user", user);
        return "admin/settings";
    }

    @PostMapping("/settings/password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 Principal principal,
                                 RedirectAttributes ra) {
        try {
            adminService.changeAdminPassword(principal.getName(), oldPassword, newPassword, confirmPassword);
            ra.addFlashAttribute("success", "Password changed successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/settings";
    }


    @PostMapping("/settings/profile")
    public String updateProfile(@RequestParam String firstName,
                                @RequestParam String lastName,
                                @RequestParam String username,
                                @RequestParam String email,
                                @RequestParam(value = "profileImage", required = false) MultipartFile profileImage,
                                Principal principal,
                                RedirectAttributes ra) {
        try {
            adminService.updateAdminProfile(
                    principal.getName(),
                    firstName,
                    lastName,
                    username,
                    email,
                    profileImage
            );
            ra.addFlashAttribute("success", "Profile updated successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/settings";
    }
}