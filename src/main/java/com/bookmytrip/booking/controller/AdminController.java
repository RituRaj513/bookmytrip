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
import java.util.Arrays;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ================= PERMISSION METHODS =================

    private User getUser(Principal principal) {
        return adminService.getCurrentLoggedInUser(principal.getName());
    }

    private boolean canView(User.PermissionLevel permission) {
        return permission == User.PermissionLevel.VIEW_ONLY
                || permission == User.PermissionLevel.ALLOW;
    }

    private boolean canPerform(User.PermissionLevel permission) {
        return permission == User.PermissionLevel.ALLOW;
    }
    private boolean isManager(User user) {
        return user != null && "MANAGER".equalsIgnoreCase(user.getRole());
    }

    private boolean isAdmin(User user) {
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    // ================= DASHBOARD =================

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal, RedirectAttributes ra) {

        User user = getUser(principal);

        if (!"ADMIN".equalsIgnoreCase(user.getRole())
                && !"MANAGER".equalsIgnoreCase(user.getRole())
                && !canView(user.getAdminPanelPermission())) {

            ra.addFlashAttribute("error", "No access to admin panel");
            return "redirect:/login?accessDenied=true";
        }
        List<Booking> bookings = adminService.getAllBookings();

        long confirmedBookings = bookings.stream()
                .filter(b -> "CONFIRMED".equalsIgnoreCase(b.getStatus()))
                .count();

        long cancelledBookings = bookings.stream()
                .filter(b -> "CANCELLED".equalsIgnoreCase(b.getStatus()))
                .count();

        long otherBookings = bookings.size() - confirmedBookings - cancelledBookings;

        double totalRevenue = bookings.stream()
                .filter(b -> b.getAmount() != null)
                .filter(b -> !"CANCELLED".equalsIgnoreCase(b.getStatus()))
                .mapToDouble(Booking::getAmount)
                .sum();

        double confirmedRevenue = bookings.stream()
                .filter(b -> b.getAmount() != null)
                .filter(b -> "CONFIRMED".equalsIgnoreCase(b.getStatus()))
                .mapToDouble(Booking::getAmount)
                .sum();

        double cancelledRevenue = bookings.stream()
                .filter(b -> b.getAmount() != null)
                .filter(b -> "CANCELLED".equalsIgnoreCase(b.getStatus()))
                .mapToDouble(Booking::getAmount)
                .sum();

        model.addAttribute("totalUsers", adminService.getTotalUsers());
        model.addAttribute("totalBookings", bookings.size());
        model.addAttribute("totalRoutes", adminService.getTotalRoutes());
        model.addAttribute("totalSchedules", adminService.getTotalSchedules());

        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("confirmedBookings", confirmedBookings);
        model.addAttribute("cancelledBookings", cancelledBookings);

        model.addAttribute("recentBookings", adminService.getRecentBookings());

        model.addAttribute("chartLabels", Arrays.asList("Confirmed", "Cancelled"));
        model.addAttribute("bookingData", Arrays.asList(confirmedBookings, cancelledBookings));
        model.addAttribute("revenueData", Arrays.asList(confirmedRevenue, cancelledRevenue));

        return "admin/dashboard";
    }


    // ================= DASHBOARD API =================
    @GetMapping("/dashboard/api")
    @ResponseBody
    public java.util.Map<String, Object> dashboardApi() {

        List<Booking> bookings = adminService.getAllBookings();

        long confirmed = bookings.stream()
                .filter(b -> "CONFIRMED".equalsIgnoreCase(b.getStatus()))
                .count();

        long cancelled = bookings.stream()
                .filter(b -> "CANCELLED".equalsIgnoreCase(b.getStatus()))
                .count();

        long other = bookings.size() - confirmed - cancelled;

        double totalRevenue = bookings.stream()
                .filter(b -> b.getAmount() != null)
                .filter(b -> !"CANCELLED".equalsIgnoreCase(b.getStatus()))
                .mapToDouble(Booking::getAmount)
                .sum();

        return java.util.Map.of(
                "totalUsers", adminService.getTotalUsers(),
                "totalBookings", bookings.size(),
                "confirmedBookings", confirmed,
                "cancelledBookings", cancelled,
                "otherBookings", other,
                "totalRevenue", totalRevenue
        );
    }

    // ================= USERS =================

    @GetMapping("/users")
    public String users(Model model, Principal principal, RedirectAttributes ra) {

        User user = getUser(principal);

        if (!canView(user.getUsersPermission())) {
            ra.addFlashAttribute("error", "No permission for Users");
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("users", adminService.getAllUsers());
        model.addAttribute("canPerform", canPerform(user.getUsersPermission()));

        return "admin/users";
    }

    @GetMapping("/users/{id}")
    public String userDetails(@PathVariable Long id, Model model,
                              Principal principal, RedirectAttributes ra) {

        User user = getUser(principal);

        if (!canView(user.getUsersPermission())) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("user", adminService.getUserById(id));
        model.addAttribute("bookings", adminService.getBookingsByUser(id));

        return "admin/user-details";
    }

    @GetMapping("/users/edit/{id}")
    public String editUserForm(@PathVariable Long id,
                               Model model,
                               Principal principal,
                               RedirectAttributes ra) {

        User currentUser = getUser(principal);

        if (!canPerform(currentUser.getUsersPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/users";
        }

        User targetUser = adminService.getUserById(id);

        boolean isAdmin = "ADMIN".equalsIgnoreCase(targetUser.getRole());
        boolean isSelf = targetUser.getId().equals(currentUser.getId());

        // ❌ ADMIN edit block
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())
                && !currentUser.isCanManageAdmins()
                && isAdmin) {

            ra.addFlashAttribute("error", "You cannot edit admin users.");
            return "redirect:/admin/users";
        }

        // ❌ SELF edit block
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())
                && !currentUser.isCanManageSelf()
                && isSelf) {

            ra.addFlashAttribute("error", "You cannot edit your own account.");
            return "redirect:/admin/users";
        }

        model.addAttribute("user", targetUser);
        return "admin/user-form";
    }

    @GetMapping("/users/new")
    public String newUserForm(Model model, Principal principal, RedirectAttributes ra) {

        User user = getUser(principal);

        if (!canPerform(user.getUsersPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/users";
        }

        model.addAttribute("user", new User());
        return "admin/user-form";
    }

    @PostMapping("/users/update")
    public String updateUser(@ModelAttribute User user,
                             Principal principal,
                             RedirectAttributes ra) {

        User currentUser = getUser(principal);

        if (!canPerform(currentUser.getUsersPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/users";
        }

        try {
            User targetUser = adminService.getUserById(user.getId());

            boolean isAdmin = "ADMIN".equalsIgnoreCase(targetUser.getRole());
            boolean isSelf = targetUser.getId().equals(currentUser.getId());

            // ❌ ADMIN block
            if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())
                    && !currentUser.isCanManageAdmins()
                    && isAdmin) {

                ra.addFlashAttribute("error", "You cannot update admin users.");
                return "redirect:/admin/users";
            }

            // ❌ SELF block
            if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())
                    && !currentUser.isCanManageSelf()
                    && isSelf) {

                ra.addFlashAttribute("error", "You cannot update your own account.");
                return "redirect:/admin/users";
            }

            adminService.saveUser(user);

            ra.addFlashAttribute("success", "User updated successfully.");

        } catch (Exception e) {
            ra.addFlashAttribute("error", "User update failed: " + e.getMessage());
        }

        return "redirect:/admin/users";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id,
                             Principal principal,
                             RedirectAttributes ra) {

        User currentUser = getUser(principal);

        if (!canPerform(currentUser.getUsersPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/users";
        }

        try {
            User targetUser = adminService.getUserById(id);

            boolean isAdmin = "ADMIN".equalsIgnoreCase(targetUser.getRole());
            boolean isSelf = targetUser.getId().equals(currentUser.getId());

            // ❌ ADMIN delete block
            if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())
                    && !currentUser.isCanManageAdmins()
                    && isAdmin) {

                ra.addFlashAttribute("error", "You cannot delete admin users.");
                return "redirect:/admin/users";
            }

            // ❌ SELF delete block
            if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())
                    && !currentUser.isCanManageSelf()
                    && isSelf) {

                ra.addFlashAttribute("error", "You cannot delete your own account.");
                return "redirect:/admin/users";
            }

            adminService.deleteUser(id);
            ra.addFlashAttribute("success", "User deleted successfully.");

        } catch (Exception e) {
            ra.addFlashAttribute("error", "Unable to delete user.");
        }

        return "redirect:/admin/users";
    }

    // ================= BOOKINGS =================

    @GetMapping("/bookings")
    public String bookings(Model model, Principal principal) {

        User user = getUser(principal);

        if (!isAdmin(user) && !isManager(user) && !canView(user.getBookingsPermission())) {
            return "redirect:/admin/dashboard";
        }

        List<Booking> bookings = adminService.getAllBookings();

        model.addAttribute("bookings", bookings);
        model.addAttribute("canPerform",
                isAdmin(user) || isManager(user) || canPerform(user.getBookingsPermission()));

        return "admin/bookings";
    }

    @GetMapping("/bookings/delete/{id}")
    public String deleteBooking(@PathVariable Long id, Principal principal) {

        User user = getUser(principal);

        if (!canPerform(user.getBookingsPermission())) {
            return "redirect:/admin/bookings";
        }

        adminService.deleteBooking(id);
        return "redirect:/admin/bookings";
    }
    // ================= BOOKING VIEW =================
    @GetMapping("/bookings/{id}")
    public String viewBooking(@PathVariable Long id,
                              Model model,
                              Principal principal,
                              RedirectAttributes ra) {

        User user = getUser(principal);

        // VIEW permission check
        if (!canView(user.getBookingsPermission())) {
            ra.addFlashAttribute("error", "No access to view booking");
            return "redirect:/admin/bookings";
        }

        model.addAttribute("booking", adminService.getBookingById(id));

        return "admin/booking-view";
    }

    // ================= CANCEL BOOKING =================
    @GetMapping("/bookings/cancel/{id}")
    public String cancelBooking(@PathVariable Long id,
                                Principal principal,
                                RedirectAttributes ra) {

        User user = getUser(principal);

        if (!canPerform(user.getBookingsPermission())) {
            ra.addFlashAttribute("error", "No permission to cancel booking");
            return "redirect:/admin/bookings";
        }

        try {

            Booking booking = adminService.getBookingById(id);

            booking.setStatus("CANCELLED");

            // Refund logic
            if (booking.getAmount() != null) {
                double refund = booking.getAmount() * 0.80; // 80% refund
                booking.setRefundAmount(refund);
            }

            booking.setPaymentStatus("REFUNDED");

            adminService.saveBooking(booking);

            ra.addFlashAttribute("success",
                    "Booking cancelled and refund processed.");

        } catch (Exception e) {

            ra.addFlashAttribute("error",
                    "Cancellation failed : " + e.getMessage());
        }

        return "redirect:/admin/bookings";
    }
    // ================= ROUTES =================

    @GetMapping("/routes")
    public String routes(Model model, Principal principal) {

        User user = getUser(principal);

        if (!isAdmin(user) && !isManager(user) && !canView(user.getRoutesPermission())) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("routes", adminService.getAllRoutes());
        model.addAttribute("canPerform",
                isAdmin(user) || isManager(user) || canPerform(user.getRoutesPermission()));

        return "admin/routes";
    }

    // ================= ROUTE CREATE =================
    @GetMapping("/routes/new")
    public String newRouteForm(Model model, Principal principal, RedirectAttributes ra) {

        User user = getUser(principal);

        if (!canPerform(user.getRoutesPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/routes";
        }

        model.addAttribute("route", new Route());
        return "admin/route-form";
    }

    // ================= ROUTE EDIT =================
    @GetMapping("/routes/edit/{id}")
    public String editRouteForm(@PathVariable Long id,
                                Model model,
                                Principal principal,
                                RedirectAttributes ra) {

        User user = getUser(principal);

        if (!canPerform(user.getRoutesPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/routes";
        }

        model.addAttribute("route", adminService.getRouteById(id));
        return "admin/route-form";
    }

    // ================= SAVE ROUTE =================
    @PostMapping("/routes/save")
    public String saveRoute(@ModelAttribute Route route,
                            Principal principal,
                            RedirectAttributes ra) {

        User user = getUser(principal);

        if (!canPerform(user.getRoutesPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/routes";
        }

        adminService.saveRoute(route);
        ra.addFlashAttribute("success", "Route saved successfully");

        return "redirect:/admin/routes";
    }

    // ================= DELETE ROUTE =================
    @GetMapping("/routes/delete/{id}")
    public String deleteRoute(@PathVariable Long id,
                              Principal principal,
                              RedirectAttributes ra) {

        User user = getUser(principal);

        if (!canPerform(user.getRoutesPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/routes";
        }

        adminService.deleteRoute(id);
        ra.addFlashAttribute("success", "Route deleted successfully");

        return "redirect:/admin/routes";
    }

    // ================= TRANSPORTS =================

    @GetMapping("/transports")
    public String transports(@RequestParam(required = false) String type,
                             Model model,
                             Principal principal) {

        User user = getUser(principal);
        if (!isAdmin(user) && !isManager(user) && !canView(user.getTransportsPermission())) {
            return "redirect:/admin/dashboard";
        }

        List<Transport> transports;

        if (type != null && !type.isBlank()) {
            transports = adminService.getAllTransports().stream()
                    .filter(t -> t.getType() != null
                            && t.getType().name().equalsIgnoreCase(type))
                    .toList();
        } else {
            transports = adminService.getAllTransports();
        }

        model.addAttribute("transports", transports);
        model.addAttribute("selectedType", type);
        model.addAttribute("canPerform",
                isAdmin(user) || isManager(user) || canPerform(user.getSchedulesPermission()));
        return "admin/transports";
    }

    @GetMapping("/transports/new")
    public String newTransportForm(Model model, Principal principal, RedirectAttributes ra) {
        User user = getUser(principal);

        if (!canPerform(user.getTransportsPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/transports";
        }

        model.addAttribute("transport", new Transport());
        model.addAttribute("routes", adminService.getAllRoutes());
        return "admin/transport-form";
    }

    @GetMapping("/transports/edit/{id}")
    public String editTransportForm(@PathVariable Long id, Model model,
                                    Principal principal, RedirectAttributes ra) {
        User user = getUser(principal);

        if (!canPerform(user.getTransportsPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/transports";
        }

        model.addAttribute("transport", adminService.getTransportById(id));
        model.addAttribute("routes", adminService.getAllRoutes());
        return "admin/transport-form";
    }

    @PostMapping("/transports/save")
    public String saveTransport(@ModelAttribute Transport transport,
                                Principal principal,
                                RedirectAttributes ra) {
        User user = getUser(principal);

        if (!canPerform(user.getTransportsPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/transports";
        }

        adminService.saveTransport(transport);
        ra.addFlashAttribute("success", "Transport saved successfully.");
        return "redirect:/admin/transports";
    }

    @GetMapping("/transports/delete/{id}")
    public String deleteTransport(@PathVariable Long id,
                                  Principal principal,
                                  RedirectAttributes ra) {
        User user = getUser(principal);

        if (!canPerform(user.getTransportsPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/transports";
        }

        adminService.deleteTransport(id);
        ra.addFlashAttribute("success", "Transport deleted successfully.");
        return "redirect:/admin/transports";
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

    // ================= SETTINGS =================

    @GetMapping("/settings")
    public String settings(Model model, Principal principal, RedirectAttributes ra) {

        User user = getUser(principal);

        if (!"MANAGER".equalsIgnoreCase(user.getRole())
                && !"ADMIN".equalsIgnoreCase(user.getRole())
                && !canView(user.getAdminPanelPermission())) {

            ra.addFlashAttribute("error", "No access to admin panel");
            return "redirect:/login?accessDenied=true";
        }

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
            adminService.changeAdminPassword(
                    principal.getName(),
                    oldPassword,
                    newPassword,
                    confirmPassword
            );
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

    // ================= SCHEDULES =================

    @GetMapping("/schedules")
    public String schedules(@RequestParam(required = false) String type,
                            Model model,
                            Principal principal) {

        User user = getUser(principal);

        if (!canView(user.getSchedulesPermission())) {
            return "redirect:/admin/dashboard";
        }

        List<Schedule> schedules;

        if (type != null && !type.isBlank()) {
            schedules = adminService.getAllSchedules().stream()
                    .filter(s -> s.getTransport() != null
                            && s.getTransport().getType() != null
                            && s.getTransport().getType().name().equalsIgnoreCase(type))
                    .toList();
        } else {
            schedules = adminService.getAllSchedules();
        }

        model.addAttribute("schedules", schedules);
        model.addAttribute("selectedType", type);
        model.addAttribute("canPerform", canPerform(user.getSchedulesPermission()));

        return "admin/schedules";
    }
    @GetMapping("/schedules/new")
    public String newScheduleForm(Model model, Principal principal, RedirectAttributes ra) {
        User user = getUser(principal);

        if (!canPerform(user.getSchedulesPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/schedules";
        }

        model.addAttribute("schedule", new Schedule());
        model.addAttribute("routes", adminService.getAllRoutes());
        model.addAttribute("transports", adminService.getAllTransports());
        return "admin/schedule-form";
    }

    @GetMapping("/schedules/edit/{id}")
    public String editScheduleForm(@PathVariable Long id, Model model,
                                   Principal principal, RedirectAttributes ra) {
        User user = getUser(principal);

        if (!canPerform(user.getSchedulesPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/schedules";
        }

        model.addAttribute("schedule", adminService.getScheduleById(id));
        model.addAttribute("routes", adminService.getAllRoutes());
        model.addAttribute("transports", adminService.getAllTransports());
        return "admin/schedule-form";
    }

    @PostMapping("/schedules/save")
    public String saveSchedule(@ModelAttribute Schedule schedule,
                               Principal principal,
                               RedirectAttributes ra) {
        User user = getUser(principal);

        if (!canPerform(user.getSchedulesPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/schedules";
        }

        adminService.saveSchedule(schedule);
        ra.addFlashAttribute("success", "Schedule saved successfully.");
        return "redirect:/admin/schedules";
    }

    @GetMapping("/schedules/delete/{id}")
    public String deleteSchedule(@PathVariable Long id,
                                 Principal principal,
                                 RedirectAttributes ra) {
        User user = getUser(principal);

        if (!canPerform(user.getSchedulesPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/schedules";
        }

        adminService.deleteSchedule(id);
        ra.addFlashAttribute("success", "Schedule deleted successfully.");
        return "redirect:/admin/schedules";
    }
}