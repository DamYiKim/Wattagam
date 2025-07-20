package com.wattagam.backend.repository;

import com.wattagam.backend.domain.RefreshToken;
import com.wattagam.backend.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByTokenValue(String tokenValue);
    Optional<RefreshToken> findByUser(User user);
    void deleteByUser(User user);
}