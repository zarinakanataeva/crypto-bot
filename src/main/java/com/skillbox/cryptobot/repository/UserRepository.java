package com.skillbox.cryptobot.repository;

import com.skillbox.cryptobot.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByTelegramId (Long telegramId);

    boolean existsByTelegramId(Long telegramId);

    List<User> findAllBySubscribePriceGreaterThan(Double currentPrice);

}
