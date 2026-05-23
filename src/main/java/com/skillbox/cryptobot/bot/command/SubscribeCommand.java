package com.skillbox.cryptobot.bot.command;

import com.skillbox.cryptobot.entity.User;
import com.skillbox.cryptobot.repository.UserRepository;
import com.skillbox.cryptobot.service.CryptoCurrencyService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.extensions.bots.commandbot.commands.IBotCommand;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Optional;

/**
 * Обработка команды подписки на курс валюты
 */
@Service
@Slf4j
@AllArgsConstructor
public class SubscribeCommand implements IBotCommand {

    private UserRepository userRepository;
    private final CryptoCurrencyService cryptoCurrencyService;

    @Override
    public String getCommandIdentifier() {
        return "subscribe";
    }

    @Override
    public String getDescription() {
        return "Подписывает пользователя на стоимость биткоина";
    }

    @Override
    public void processMessage(AbsSender absSender, Message message, String[] arguments) {
        Long chatId = message.getChatId();

        if (arguments.length == 0 || !arguments[0].matches("\\d+(\\.\\d+)?")) {
            sendTextMessage(absSender, chatId, "Укажите цену числом, например: /subscribe 78000");
            return;
        }

        double price = Double.parseDouble(arguments[0]);

        userRepository.findByTelegramId(chatId).ifPresentOrElse(
                user -> {
                    user.setSubscribePrice(price);
                    userRepository.save(user);

                    String currentPrice = getBitcoinPrice();

                    sendTextMessage(absSender, chatId, String.format(
                            "Текущая цена биткоина: %s USD\nНовая подписка создана на стоимость %.2f USD",
                            currentPrice, price));
                },
                () -> {
                    sendTextMessage(absSender, chatId, "Сначала введите команду /start для регистрации");
                }
        );
    }

    private String getBitcoinPrice() {
        try {
            return String.valueOf(cryptoCurrencyService.getBitcoinPrice());
        } catch (Exception e) {
            log.error("Ошибка при получении цены биткоина", e);
            return "неизвестна";
        }
    }

    private void sendTextMessage(AbsSender absSender, Long chatId, String text) {
        SendMessage answer = new SendMessage();
        answer.setChatId(chatId.toString());
        answer.setText(text);
        try {
            absSender.execute(answer);
        } catch (TelegramApiException e) {
            log.error("Ошибка при отправке сообщения", e);
        }

    }
}