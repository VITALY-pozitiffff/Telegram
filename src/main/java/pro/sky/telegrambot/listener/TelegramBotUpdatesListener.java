package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private NotificationTaskRepository notificationTaskRepository;

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);
            String userText = update.message().text();

            Pattern pattern = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})\\s+(.*)");
            Matcher matcher = pattern.matcher(userText.trim());
            userText.trim();
            System.out.println(userText);
            if (matcher.matches()) {
                String dateTimeStr = matcher.group(1);
                String reminderText = matcher.group(2);


                LocalDateTime scheduledTime = LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                );



                NotificationTask task = new NotificationTask();
                task.setChatId(update.message().chat().id().toString());
                task.setMessageText(reminderText);
                task.setScheduledTime(scheduledTime);


                notificationTaskRepository.save(task);


                SendMessage response = new SendMessage(update.message().chat().id(),
                        "Напоминание \"" + reminderText + "\" назначено на " + dateTimeStr);
                telegramBot.execute(response);
            } else {

                SendMessage errorResponse = new SendMessage(update.message().chat().id(),
                        "Сообщение не соответствует формату!\n" +
                                "Правильный формат:\n" +
                                "DD.MM.YYYY HH:MM Текст напоминания`");
                telegramBot.execute(errorResponse);
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }
}