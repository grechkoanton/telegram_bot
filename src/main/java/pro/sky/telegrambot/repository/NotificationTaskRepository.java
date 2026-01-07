package pro.sky.telegrambot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pro.sky.telegrambot.model.NotificationTask;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificationTaskRepository extends JpaRepository<NotificationTask, Long> {

    @Query("SELECT n FROM NotificationTask n WHERE n.dateTime = :dateTime")
    List<NotificationTask> findAllByDateTime(@Param("dateTime") LocalDateTime dateTime);

    //Дополнительный метод для поиска задач по chatId
    List<NotificationTask> findAllByChatId(Long chatId);
}
