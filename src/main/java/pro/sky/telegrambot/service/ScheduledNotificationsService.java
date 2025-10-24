package pro.sky.telegrambot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class ScheduledNotificationsService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledNotificationsService.class);

    @Autowired
    private NotificationTaskRepository notificationTaskRepository;

    @Autowired
    private NotificationsSenderService notificationsSenderService;

    // Шедулер выполняется каждые 1 минуты
    @Scheduled(cron = "0 0/1 * * * ?")
    public void checkAndSendNotifications() {
        log.info("Запуск проверки уведомлений...");

        // Берём текущее время и обрезаем до минут
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

        List<NotificationTask> tasksToNotify = notificationTaskRepository.findByScheduledTime(now);

        for (NotificationTask task : tasksToNotify) {
            notificationsSenderService.sendNotification(task);
        }
    }
}
