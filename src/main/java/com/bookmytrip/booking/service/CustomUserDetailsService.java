package com.bookmytrip.booking.service;

import com.bookmytrip.booking.model.User;
import com.bookmytrip.booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {

        User user = userRepository.findByUsername(usernameOrEmail)
                .orElseGet(() -> userRepository.findByEmail(usernameOrEmail).orElse(null));

        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        // ROLE
        authorities.add(new SimpleGrantedAuthority(user.getRole()));

        // ADMIN ROLE = FULL ACCESS
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            authorities.add(new SimpleGrantedAuthority("ADMIN_PANEL"));
            authorities.add(new SimpleGrantedAuthority("MANAGE_USERS"));
            authorities.add(new SimpleGrantedAuthority("MANAGE_BOOKINGS"));
            authorities.add(new SimpleGrantedAuthority("MANAGE_ROUTES"));
            authorities.add(new SimpleGrantedAuthority("MANAGE_TRANSPORTS"));
            authorities.add(new SimpleGrantedAuthority("MANAGE_SCHEDULES"));
        }

        if ("MANAGER".equalsIgnoreCase(user.getRole())) {
            authorities.add(new SimpleGrantedAuthority("MANAGER"));
        }
        // ENUM PERMISSION SYSTEM
        if (user.getAdminPanelPermission() == User.PermissionLevel.ALLOW
                || user.getAdminPanelPermission() == User.PermissionLevel.VIEW_ONLY) {
            authorities.add(new SimpleGrantedAuthority("ADMIN_PANEL"));
        }

        if (user.getUsersPermission() == User.PermissionLevel.ALLOW
                || user.getUsersPermission() == User.PermissionLevel.VIEW_ONLY) {
            authorities.add(new SimpleGrantedAuthority("MANAGE_USERS"));
        }

        if (user.getBookingsPermission() == User.PermissionLevel.ALLOW
                || user.getBookingsPermission() == User.PermissionLevel.VIEW_ONLY) {
            authorities.add(new SimpleGrantedAuthority("MANAGE_BOOKINGS"));
        }

        if (user.getRoutesPermission() == User.PermissionLevel.ALLOW
                || user.getRoutesPermission() == User.PermissionLevel.VIEW_ONLY) {
            authorities.add(new SimpleGrantedAuthority("MANAGE_ROUTES"));
        }

        if (user.getTransportsPermission() == User.PermissionLevel.ALLOW
                || user.getTransportsPermission() == User.PermissionLevel.VIEW_ONLY) {
            authorities.add(new SimpleGrantedAuthority("MANAGE_TRANSPORTS"));
        }

        if (user.getSchedulesPermission() == User.PermissionLevel.ALLOW
                || user.getSchedulesPermission() == User.PermissionLevel.VIEW_ONLY) {
            authorities.add(new SimpleGrantedAuthority("MANAGE_SCHEDULES"));
        }

        return new org.springframework.security.core.userdetails.User(
                usernameOrEmail,
                user.getPassword(),
                user.isEnabled(),
                true,
                true,
                true,
                authorities
        );
    }
}