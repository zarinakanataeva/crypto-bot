package com.skillbox.cryptobot.service;

import com.skillbox.cryptobot.bot.CryptoBot;
import com.skillbox.cryptobot.client.BinanceClient;
import com.skillbox.cryptobot.entity.User;
import com.skillbox.cryptobot.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Service
@Slf4j
public class NotificationService {

    private final BinanceClient binanceClient;
    private final UserRepository userRepository;
    private final CryptoBot cryptoBot;


    @Value("${notification.delay.ms:600000}")
    private Long notificationDelay;

    public NotificationService(BinanceClient binanceClient, UserRepository userRepository, @Lazy CryptoBot cryptoBot) {
        this.binanceClient = binanceClient;
        this.userRepository = userRepository;
        this.cryptoBot = cryptoBot;
    }

    @Scheduled(fixedDelayString = "${notification.check-interval-ms}")
    public void sendPriceNotifications() {
        try {
            double currentPrice = binanceClient.getBitcoinPrice();

            List<User> users = userRepository.findAllBySubscribePriceGreaterThan(currentPrice);

            users.stream()
                    .filter(this::shouldNotify)
                    .forEach(user -> {
                        sendNotification(user, currentPrice);
                        updateLastNotificationTime(user);
                    });
        } catch (IOException e) {
            log.error("Ошибка при получении цены биткоина", e);
        }
    }

    private boolean shouldNotify(User user) {
        Timestamp lastNotificationTime = user.getLastNotificationTime();

        return lastNotificationTime == null ||
                lastNotificationTime.toInstant()
                        .isBefore(Instant.now().minusMillis(notificationDelay));
    }

    private void sendNotification(User user, double currentPrice) {
        SendMessage message = new SendMessage();
        message.setChatId(user.getTelegramId().toString());
        message.setText("Пора покупать, стоимость биткоина " + currentPrice + " USD");
        try {
            cryptoBot.execute(message);
        } catch (TelegramApiException e) {
            log.error("Ошибка отправки уведомления пользователю {}", user.getTelegramId(), e);
        }
    }

    private void updateLastNotificationTime(User user) {
        user.setLastNotificationTime(Timestamp.from(Instant.now()));
        userRepository.save(user);
    }
}
