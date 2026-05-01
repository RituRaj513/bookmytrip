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

    // ================= DASHBOARD =================

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal, RedirectAttributes ra) {

        User user = getUser(principal);

        if (!canView(user.getAdminPanelPermission())) {
            ra.addFlashAttribute("error", "No access to admin panel");
            return "redirect:/user/dashboard";
        }

        model.addAttribute("totalUsers", adminService.getTotalUsers());
        model.addAttribute("totalBookings", adminService.getTotalBookings());
        model.addAttribute("totalRoutes", adminService.getTotalRoutes());
        model.addAttribute("totalSchedules", adminService.getTotalSchedules());
        model.addAttribute("recentBookings", adminService.getRecentBookings());

        return "admin/dashboard";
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

        // permission check
        if (!canPerform(currentUser.getUsersPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/users";
        }

        User targetUser = adminService.getUserById(id);

        // ❌ USER cannot edit ADMIN
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())
                && "ADMIN".equalsIgnoreCase(targetUser.getRole())) {

            ra.addFlashAttribute("error", "You cannot edit admin users.");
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

        // permission check
        if (!canPerform(currentUser.getUsersPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/users";
        }

        try {
            if (user.getId() != null) {

                User targetUser = adminService.getUserById(user.getId());

                // ❌ USER cannot update ADMIN
                if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())
                        && "ADMIN".equalsIgnoreCase(targetUser.getRole())) {

                    ra.addFlashAttribute("error", "You cannot update admin users.");
                    return "redirect:/admin/users";
                }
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

        // permission check
        if (!canPerform(currentUser.getUsersPermission())) {
            ra.addFlashAttribute("error", "Only view permission");
            return "redirect:/admin/users";
        }

        try {
            User targetUser = adminService.getUserById(id);

            // ❌ USER cannot delete ADMIN
            if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())
                    && "ADMIN".equalsIgnoreCase(targetUser.getRole())) {

                ra.addFlashAttribute("error", "You cannot delete admin users.");
                return "redirect:/admin/users";
            }

            // ❌ self delete block
            if (targetUser.getEmail() != null
                    && targetUser.getEmail().equals(principal.getName())) {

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

        if (!canView(user.getBookingsPermission())) {
            return "redirect:/admin/dashboard";
        }

        List<Booking> bookings = adminService.getAllBookings();

        model.addAttribute("bookings", bookings);
        model.addAttribute("canPerform", canPerform(user.getBookingsPermission()));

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
    // ================= ROUTES =================

    @GetMapping("/routes")
    public String routes(Model model, Principal principal) {

        User user = getUser(principal);

        if (!canView(user.getRoutesPermission())) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("routes", adminService.getAllRoutes());
        model.addAttribute("canPerform", canPerform(user.getRoutesPermission()));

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
    public String transports(Model model, Principal principal) {

        User user = getUser(principal);

        if (!canView(user.getTransportsPermission())) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("transports", adminService.getAllTransports());
        model.addAttribute("canPerform", canPerform(user.getTransportsPermission()));

        return "admin/transports";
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

        if (!canView(user.getAdminPanelPermission())) {
            ra.addFlashAttribute("error", "No access to settings");
            return "redirect:/admin/dashboard";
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
    public String schedules(Model model, Principal principal) {

        User user = getUser(principal);

        if (!canView(user.getSchedulesPermission())) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("schedules", adminService.getAllSchedules());
        model.addAttribute("canPerform", canPerform(user.getSchedulesPermission()));

        return "admin/schedules";
    }
}