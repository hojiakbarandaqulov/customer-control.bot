package io.munkush.app.db.repositories;

import io.munkush.app.db.entities.BotUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface BotRepository extends JpaRepository<BotUser, Long> {
    @Query("SELECT a.survey.id FROM BotUser u JOIN u.answers a WHERE u.chatId = :chatId")
    List<UUID> findAnsweredSurveyIds(@Param("chatId") Long chatId);
}
