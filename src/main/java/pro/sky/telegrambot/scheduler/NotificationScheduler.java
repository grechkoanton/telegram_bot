package pro.sky.telegrambot.scheduler;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class NotificationScheduler {

    private static final Logger logger = LoggerFactory.getLogger(NotificationScheduler.class);

    @Autowired
    private NotificationTaskRepository repository;

    @Autowired
    private TelegramBot telegramBot;

    @Scheduled(cron = "0 0/1 * * * *")
    @Transactional
    public void sendNotifications() {
        try {
            LocalDateTime currentTime = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
            logger.info("Проверка напоминаний на время: {}", currentTime);

            List<NotificationTask> tasks = repository.findAllByDateTime(currentTime);

            if (tasks.isEmpty()) {
                logger.info("Напоминаний на {} не найдено", currentTime);
                return;
            }

            logger.info("Найдено напоминаний: {}", tasks.size());

            for (NotificationTask task : tasks) {
                String messageText = String.format("Напоминание: %s", task.getMessage());

                SendMessage message = new SendMessage(task.getChatId(), messageText);

                SendResponse response = telegramBot.execute(message);

                if (response.isOk()) {
                    logger.info("Отправлено напоминание chatId={}: {}",
                            task.getChatId(), task.getMessage());

                    repository.delete(task);
                } else {
                    logger.error("Ошибка отправки напоминания chatId={}: {}",
                            task.getChatId(), response.errorCode());
                }
            }

        } catch (Exception e) {
            logger.error("Ошибка в шедулере напоминаний", e);
        }
    }
}
