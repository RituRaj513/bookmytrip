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
                        .hasAnyAuthority("USER", "ADMIN", "MANAGER")
                        .requestMatchers("/admin/dashboard/api")
                        .hasAnyAuthority("ADMIN", "MANAGER", "ADMIN_PANEL")
                        .requestMatchers("/admin", "/admin/", "/admin/dashboard")
                        .hasAnyAuthority("ADMIN", "MANAGER", "ADMIN_PANEL")
                        // USERS PAGE
                        .requestMatchers("/admin/users/**")
                        .hasAnyAuthority("ADMIN", "MANAGE_USERS")

                        // BOOKINGS PAGE
                        .requestMatchers("/admin/bookings", "/admin/bookings/**")
                        .hasAnyAuthority("ADMIN", "MANAGER", "MANAGE_BOOKINGS")

                        // ROUTES PAGE
                        .requestMatchers("/admin/routes", "/admin/routes/**")
                        .hasAnyAuthority("ADMIN", "MANAGER", "MANAGE_ROUTES")

                        // TRANSPORTS PAGE
                        .requestMatchers("/admin/transports", "/admin/transports/**")
                        .hasAnyAuthority("ADMIN", "MANAGER", "MANAGE_TRANSPORTS")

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

                            boolean hasAdminAccess = authentication.getAuthorities().stream()
                                    .anyMatch(a ->
                                            a.getAuthority().equals("ADMIN") ||
                                                    a.getAuthority().equals("MANAGER") ||
                                                    a.getAuthority().equals("ADMIN_PANEL")
                                    );

                            if (hasAdminAccess) {
                                response.sendRedirect("/admin/dashboard");
                            } else {
                                response.sendRedirect("/user/dashboard");
                            }
                        })
                        .failureUrl("/login?error=true")
                        .permitAll()
                )

                .exceptionHandling(exception -> exception
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            var authentication = org.springframework.security.core.context.SecurityContextHolder
                                    .getContext()
                                    .getAuthentication();

                            boolean hasAdminAccess = authentication != null
                                    && authentication.getAuthorities().stream()
                                    .anyMatch(a ->
                                            a.getAuthority().equals("ADMIN") ||
                                                    a.getAuthority().equals("MANAGER") ||
                                                    a.getAuthority().equals("ADMIN_PANEL")
                                    );

                            if (hasAdminAccess) {
                                response.sendRedirect("/admin/dashboard");
                            } else {
                                response.sendRedirect("/login?accessDenied=true");
                            }
                        })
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