package com.example.user_service.repository;

import com.example.user_service.entity.RefreshToken;
import com.example.user_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {
    Optional<RefreshToken> findByToken(String token);
    Optional<RefreshToken> findByUserAndRevokedFalse(User user);
    void deleteByExpiryDateBefore(LocalDateTime date);
    void deleteByUserId(String userId);
}
