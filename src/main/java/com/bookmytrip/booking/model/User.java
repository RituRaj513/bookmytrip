package com.bookmytrip.booking.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    public enum PermissionLevel {
        NO_ACCESS,
        VIEW_ONLY,
        ALLOW
    }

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
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PermissionLevel adminPanelPermission = PermissionLevel.NO_ACCESS;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PermissionLevel usersPermission = PermissionLevel.NO_ACCESS;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PermissionLevel bookingsPermission = PermissionLevel.NO_ACCESS;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PermissionLevel routesPermission = PermissionLevel.NO_ACCESS;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PermissionLevel transportsPermission = PermissionLevel.NO_ACCESS;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PermissionLevel schedulesPermission = PermissionLevel.NO_ACCESS;

    @Column(nullable = false)
    private boolean canManageAdmins = false;

    @Column(nullable = false)
    private boolean canManageSelf = false;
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

    public PermissionLevel getAdminPanelPermission() {
        return adminPanelPermission;
    }

    public void setAdminPanelPermission(PermissionLevel adminPanelPermission) {
        this.adminPanelPermission = adminPanelPermission;
    }

    public PermissionLevel getUsersPermission() {
        return usersPermission;
    }

    public void setUsersPermission(PermissionLevel usersPermission) {
        this.usersPermission = usersPermission;
    }

    public PermissionLevel getBookingsPermission() {
        return bookingsPermission;
    }

    public void setBookingsPermission(PermissionLevel bookingsPermission) {
        this.bookingsPermission = bookingsPermission;
    }

    public PermissionLevel getRoutesPermission() {
        return routesPermission;
    }

    public void setRoutesPermission(PermissionLevel routesPermission) {
        this.routesPermission = routesPermission;
    }

    public PermissionLevel getTransportsPermission() {
        return transportsPermission;
    }

    public void setTransportsPermission(PermissionLevel transportsPermission) {
        this.transportsPermission = transportsPermission;
    }

    public PermissionLevel getSchedulesPermission() {
        return schedulesPermission;
    }

    public void setSchedulesPermission(PermissionLevel schedulesPermission) {
        this.schedulesPermission = schedulesPermission;
    }
    public boolean isCanManageAdmins() {
        return canManageAdmins;
    }

    public void setCanManageAdmins(boolean canManageAdmins) {
        this.canManageAdmins = canManageAdmins;
    }

    public boolean isCanManageSelf() {
        return canManageSelf;
    }

    public void setCanManageSelf(boolean canManageSelf) {
        this.canManageSelf = canManageSelf;
    }
    // ================= HELPER METHODS =================

    public boolean canView(User.PermissionLevel permission) {
        return permission == PermissionLevel.VIEW_ONLY || permission == PermissionLevel.ALLOW;
    }

    public boolean canPerform(User.PermissionLevel permission) {
        return permission == PermissionLevel.ALLOW;
    }
}