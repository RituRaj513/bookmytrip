package com.bookmytrip.booking.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ================= BASIC INFO =================
    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    // ================= AUTH =================
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role = "USER";

    @Column(nullable = false)
    private boolean enabled = true;

    // ================= PROFILE =================
    private String profileImage;

    // ================= ADMIN PERMISSIONS =================
    @Column(nullable = false)
    private boolean canAccessAdminPanel = false;

    @Column(nullable = false)
    private boolean canManageUsers = false;

    @Column(nullable = false)
    private boolean canManageBookings = false;

    @Column(nullable = false)
    private boolean canManageRoutes = false;

    @Column(nullable = false)
    private boolean canManageTransports = false;

    @Column(nullable = false)
    private boolean canManageSchedules = false;

    // ================= CONSTRUCTORS =================
    public User() {
    }

    public User(String firstName, String lastName, String username, String email, String password, String role) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.enabled = true;
    }

    // ================= GETTERS & SETTERS =================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public boolean isCanAccessAdminPanel() {
        return canAccessAdminPanel;
    }

    public void setCanAccessAdminPanel(boolean canAccessAdminPanel) {
        this.canAccessAdminPanel = canAccessAdminPanel;
    }

    public boolean isCanManageUsers() {
        return canManageUsers;
    }

    public void setCanManageUsers(boolean canManageUsers) {
        this.canManageUsers = canManageUsers;
    }

    public boolean isCanManageBookings() {
        return canManageBookings;
    }

    public void setCanManageBookings(boolean canManageBookings) {
        this.canManageBookings = canManageBookings;
    }

    public boolean isCanManageRoutes() {
        return canManageRoutes;
    }

    public void setCanManageRoutes(boolean canManageRoutes) {
        this.canManageRoutes = canManageRoutes;
    }

    public boolean isCanManageTransports() {
        return canManageTransports;
    }

    public void setCanManageTransports(boolean canManageTransports) {
        this.canManageTransports = canManageTransports;
    }

    public boolean isCanManageSchedules() {
        return canManageSchedules;
    }

    public void setCanManageSchedules(boolean canManageSchedules) {
        this.canManageSchedules = canManageSchedules;
    }
}