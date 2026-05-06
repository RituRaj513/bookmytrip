package com.bookmytrip.booking.config;

import com.bookmytrip.booking.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/", "/login", "/register",
                                "/auth/**",
                                "/css/**", "/js/**", "/images/**",
                                "/uploads/**"
                        ).permitAll()

                        // USER PANEL
                        .requestMatchers("/user/**")
                        .hasAnyAuthority("USER", "ADMIN")
                        .requestMatchers("/admin/dashboard/api").permitAll()
                        .requestMatchers("/admin", "/admin/", "/admin/dashboard")
                        .hasAnyAuthority("ADMIN", "ADMIN_PANEL")
                        // USERS PAGE
                        .requestMatchers("/admin/users/**")
                        .hasAnyAuthority("ADMIN", "MANAGE_USERS")

                        // BOOKINGS PAGE
                        .requestMatchers("/admin/bookings/**")
                        .hasAnyAuthority("ADMIN", "MANAGE_BOOKINGS")

                        // ROUTES PAGE
                        .requestMatchers("/admin/routes/**")
                        .hasAnyAuthority("ADMIN", "MANAGE_ROUTES")

                        // TRANSPORTS PAGE
                        .requestMatchers("/admin/transports/**")
                        .hasAnyAuthority("ADMIN", "MANAGE_TRANSPORTS")

                        // SCHEDULES PAGE
                        .requestMatchers("/admin/schedules/**")
                        .hasAnyAuthority("ADMIN", "MANAGE_SCHEDULES")

                        // SETTINGS (only full admin)
                        .requestMatchers("/admin/settings/**")
                        .hasAuthority("ADMIN")

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler((request, response, authentication) -> {

                            boolean isAdminRole = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ADMIN"));

                            if (isAdminRole) {
                                response.sendRedirect("/admin/dashboard");
                            } else {
                                response.sendRedirect("/user/dashboard");
                            }
                        })
                        .failureUrl("/login?error=true")
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )

                .sessionManagement(session -> session
                        .maximumSessions(1)
                        .maxSessionsPreventsLogin(false)
                )

                .authenticationProvider(authenticationProvider());

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider auth = new DaoAuthenticationProvider();
        auth.setUserDetailsService(customUserDetailsService);
        auth.setPasswordEncoder(passwordEncoder());
        return auth;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}