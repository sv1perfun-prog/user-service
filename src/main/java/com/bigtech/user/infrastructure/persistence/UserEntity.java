package com.bigtech.user.infrastructure.persistence;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.bigtech.user.domain.model.Role;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class UserEntity {

    private static final String PASSWORD_HASH_COLUMN = "password_hash";
    private static final String FULL_NAME_COLUMN = "full_name";
    private static final String BIRTH_DATE_COLUMN = "birth_date";
    private static final String REGISTERED_AT_COLUMN = "registered_at";
    private static final String EMAIL_VERIFIED_COLUMN = "email_verified";
    private static final String GOOGLE_SUBJECT_COLUMN = "google_subject";
    private static final int ROLE_LENGTH = 20;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = PASSWORD_HASH_COLUMN)
    private String passwordHash;

    @Column(name = FULL_NAME_COLUMN, nullable = false, length = 255)
    private String fullName;

    @Column(name = BIRTH_DATE_COLUMN)
    private LocalDate birthDate;

    @Column(name = REGISTERED_AT_COLUMN, nullable = false)
    private Instant registeredAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = ROLE_LENGTH)
    private Role role;

    @Column(name = EMAIL_VERIFIED_COLUMN, nullable = false)
    private boolean emailVerified;

    @Column(name = GOOGLE_SUBJECT_COLUMN, unique = true, length = 255)
    private String googleSubject;
}
