package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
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

    private static final Pattern TASK_PATTERN =
            Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);

            if (update.message() != null && update.message().text() != null) {
                String messageText = update.message().text();
                Long chatId = update.message().chat().id();

                if ("/start".equals(messageText)) {
                    String greeting = "Привет! Я бот-напоминалка. \n" +
                            "Отправь мне задачу в формате:\n" +
                            "**07.01.2026 21:00 Сделать домашнюю работу**";
                    SendMessage message = new SendMessage(chatId, greeting);
                    telegramBot.execute(message);
                }
                else {
                    parseAndSaveNotification(messageText, chatId);
                }
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    //МЕТОД ДЛЯ ПАРСИНГА!
    private void parseAndSaveNotification(String text, Long chatId) {
        Matcher matcher = TASK_PATTERN.matcher(text);

        if (matcher.matches()) {
            try {
                String dateTimeStr = matcher.group(1);
                String taskText = matcher.group(3);

                LocalDateTime dateTime = LocalDateTime.parse(
                        dateTimeStr,
                        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                );

                if (dateTime.isBefore(LocalDateTime.now())) {
                    sendMessage(chatId, "Нельзя установить напоминание в прошлом!");
                    return;
                }

                NotificationTask task = new NotificationTask();
                task.setChatId(chatId);
                task.setMessage(taskText);
                task.setDateTime(dateTime);

                notificationTaskRepository.save(task);

                String confirmation = String.format(
                        "Напоминание установлено на %s:\n%s",
                        dateTimeStr, taskText
                );
                sendMessage(chatId, confirmation);

                logger.info("Сохранено напоминание: chatId={}, dateTime={}, message={}",
                        chatId, dateTime, taskText);

            } catch (DateTimeParseException e) {
                sendMessage(chatId,
                        "Неверный формат даты. Используйте: ДД.ММ.ГГГГ ЧЧ:мм\n" +
                                "Пример: 07.01.2026 21:00 Сделать домашнюю работу");
            }
        } else {
            sendMessage(chatId,
                    "Неверный формат сообщения.\n" +
                            "Используйте: ДД.ММ.ГГГГ ЧЧ:мм Текст напоминания\n" +
                            "Пример: 07.01.2026 21:00 Сделать домашнюю работу\n\n" +
                            "Для справки отправьте /start");
        }
    }

    private void sendMessage(Long chatId, String text) {
        SendMessage message = new SendMessage(chatId, text);
        SendResponse response = telegramBot.execute(message);

        if (!response.isOk()) {
            logger.error("Failed to send message to {}: {}", chatId, response.errorCode());
        }
    }

}
