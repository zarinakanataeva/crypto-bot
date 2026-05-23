package com.skillbox.cryptobot.bot.command;

import com.skillbox.cryptobot.entity.User;
import com.skillbox.cryptobot.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.extensions.bots.commandbot.commands.IBotCommand;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;


/**
 * Обработка команды начала работы с ботом
 */
@Service
@AllArgsConstructor
@Slf4j
public class StartCommand implements IBotCommand {

    private UserRepository userRepository;

    @Override
    public String getCommandIdentifier() {
        return "start";
    }

    @Override
    public String getDescription() {
        return "Запускает бота";
    }

    @Override
    public void processMessage(AbsSender absSender, Message message, String[] arguments) {

        Long chatId = message.getChatId();


        if(!userRepository.existsByTelegramId(chatId)) {
            User newUser = new User();
            newUser.setTelegramId(chatId);
            newUser.setSubscribePrice(null);

            userRepository.save(newUser);
            log.info("Зарегистрирован новый пользователь: {}", chatId);
        }

        SendMessage answer = new SendMessage();
        answer.setChatId(message.getChatId());

        answer.setText("""
                Привет! Данный бот помогает отслеживать стоимость биткоина.
                Поддерживаемые команды:
                 /get_price - получить стоимость биткоина
                 /subscribe [число] - подписаться к цену
                 /get_subscription - моя подписка
                 /unsubscribe - отменить подписку
                """);
        try {
            absSender.execute(answer);
        } catch (TelegramApiException e) {
            log.error("Возникла ошибка в /start методе", e);
        }
    }

}