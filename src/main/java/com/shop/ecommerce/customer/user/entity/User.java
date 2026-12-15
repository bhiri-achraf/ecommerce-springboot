package com.shop.ecommerce.customer.user.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jdk.jfr.Timestamp;

import java.time.Instant;
import java.util.Locale;

@Entity

@Table(name = "users")
public class User extends BaseEntity {

    @Column(nullable = false,unique = true)
    @Email
    private String email;


    private Instant emailVerifiedAt;

    @Column(nullable = false)
    private String username;
    // never put this field in a response
    private String passwordHash;

    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserType userType= UserType.PERSON;


    private String companyRef;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole userRole = UserRole.CLIENT;

    String avatarUrl;

    @Column(nullable = false)
    private boolean active = true;

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email.toLowerCase(Locale.ROOT);
    }
    public Instant getEmailVerifiedAt() {
        return emailVerifiedAt;
    }
    public void setEmailVerifiedAt(Instant emailVerifiedAt) {
        this.emailVerifiedAt = emailVerifiedAt;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getPhoneNumber() {
        return phoneNumber;
    }
    public void setPhoneNumber(String phone) {
        this.phoneNumber = phone;
    }
    public UserType getUserType() {
        return userType;
    }
    public void setUserType(UserType userType) {
        this.userType = userType;
    }
    public String getCompanyRef() {
        return companyRef;
    }
    public void setCompanyRef(String companyRef) {
        this.companyRef = companyRef;
    }
    public UserRole getUserRole() {
        return userRole;
    }
    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }
    public String getAvatarUrl() {
        return avatarUrl;
    }
    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
    public boolean isActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
