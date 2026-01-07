package pro.sky.telegrambot.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity //указывает, что это класс-сущность JPA
@Table(name = "notification_task") //связывает класс с таблицей в БД
public class NotificationTask {

    @Id //указывают на первичный ключ с автоинкрементом
    @GeneratedValue(strategy = GenerationType.IDENTITY) //указывают на первичный ключ с автоинкрементом
    private Long id;

    @Column(name = "chat_id", nullable = false)
    private Long chatId;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "date_time", nullable = false)
    private LocalDateTime dateTime; //LocalDateTime-используется для хранения даты и времени

    public NotificationTask() {
        // Пустой конструктор необходим для JPA
    }

    public NotificationTask(Long chatId, LocalDateTime dateTime, String message) {
        this.chatId = chatId;
        this.dateTime = dateTime;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getChatId() {
        return chatId;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    @Override
    public String toString() {
        return "NotificationTask{" +
                "id=" + id +
                ", chatId=" + chatId +
                ", message='" + message + '\'' +
                ", dateTime=" + dateTime +
                '}';
    }
}
