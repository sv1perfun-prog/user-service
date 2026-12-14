package com.bigtech.user.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataAccessTokenRepository extends JpaRepository<AccessTokenEntity, String> {
}
