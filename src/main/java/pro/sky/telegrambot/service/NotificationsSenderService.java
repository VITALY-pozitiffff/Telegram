package pro.sky.telegrambot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;

@Service
public class NotificationsSenderService {

    private static final Logger log = LoggerFactory.getLogger(NotificationsSenderService.class);

    @Autowired
    private TelegramBot telegramBot;

    public void sendNotification(NotificationTask task) {
        long chatId = Long.parseLong(task.getChatId());
        String text = task.getMessageText();

        SendMessage request = new SendMessage(chatId, text);
        telegramBot.execute(request);

        log.info("Уведомление отправлено в чат {} с текстом: {}", chatId, text);
    }
}