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

        // 🔥 permissions list
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        // role
        authorities.add(new SimpleGrantedAuthority(user.getRole()));

        // custom permissions
        if (user.isCanAccessAdminPanel()) {
            authorities.add(new SimpleGrantedAuthority("ADMIN_PANEL"));
        }
        if (user.isCanManageUsers()) {
            authorities.add(new SimpleGrantedAuthority("MANAGE_USERS"));
        }
        if (user.isCanManageBookings()) {
            authorities.add(new SimpleGrantedAuthority("MANAGE_BOOKINGS"));
        }
        if (user.isCanManageRoutes()) {
            authorities.add(new SimpleGrantedAuthority("MANAGE_ROUTES"));
        }
        if (user.isCanManageTransports()) {
            authorities.add(new SimpleGrantedAuthority("MANAGE_TRANSPORTS"));
        }
        if (user.isCanManageSchedules()) {
            authorities.add(new SimpleGrantedAuthority("MANAGE_SCHEDULES"));
        }

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.isEnabled(),
                true,
                true,
                true,
                authorities
        );
    }
}