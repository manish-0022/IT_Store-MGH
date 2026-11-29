package com.hospital.itstore.model;

import jakarta.persistence.*;

@Entity
@Table(name = "app_users")
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username; // Login ID

    @Column(nullable = false)
    private String password;

    private String fullName;
    private String employeeId;

    private String role; // "ADMIN" या "STAFF"
    private boolean canReceive; // स्टोर से सामान रिसीव करने की परमिशन
    private boolean canIssue;   // डिपार्टमेंट को सामान इशू करने की परमिशन

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isCanReceive() { return canReceive; }
    public void setCanReceive(boolean canReceive) { this.canReceive = canReceive; }
    public boolean isCanIssue() { return canIssue; }
    public void setCanIssue(boolean canIssue) { this.canIssue = canIssue; }
}