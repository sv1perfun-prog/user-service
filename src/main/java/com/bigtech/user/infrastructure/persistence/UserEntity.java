package com.bigtech.user.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = UserEntity.TABLE)
@Getter
@Setter
@NoArgsConstructor
public class UserEntity {

    static final String TABLE = "users";
    private static final String PASSWORD_HASH_COLUMN = "password_hash";
    private static final String FULL_NAME_COLUMN = "full_name";
    private static final String BIRTH_DATE_COLUMN = "birth_date";
    private static final String REGISTERED_AT_COLUMN = "registered_at";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = PASSWORD_HASH_COLUMN, nullable = false)
    private String passwordHash;

    @Column(name = FULL_NAME_COLUMN, nullable = false, length = 255)
    private String fullName;

    @Column(name = BIRTH_DATE_COLUMN, nullable = false)
    private LocalDate birthDate;

    @Column(name = REGISTERED_AT_COLUMN, nullable = false)
    private Instant registeredAt;
}
