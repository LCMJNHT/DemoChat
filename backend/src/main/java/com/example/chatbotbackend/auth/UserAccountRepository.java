package com.example.chatbotbackend.auth;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {
    Optional<UserAccount> findByEmailOrUsername(String email, String username);

    boolean existsByEmailOrUsername(String email, String username);
}
