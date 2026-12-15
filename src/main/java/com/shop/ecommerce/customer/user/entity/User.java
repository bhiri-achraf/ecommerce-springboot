package com.shop.ecommerce.customer.user.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jdk.jfr.Timestamp;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.Locale;

@Entity

@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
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

    private String avatarUrl;

    @Column(nullable = false)
    private boolean active = true;

    // emails are always stored in lowercase, so login finds them whatever the case typed
    public void setEmail(String email) {
        this.email = email.toLowerCase(Locale.ROOT);
    }
}
