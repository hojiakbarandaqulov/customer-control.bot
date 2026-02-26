package io.munkush.app.db.repositories;

import io.munkush.app.db.entities.Survey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SurveyRepository extends JpaRepository<Survey, UUID> {
    List<Survey> findAllByOrderByPositionAsc();

    Survey findFirstByIdGreaterThanOrderByIdAsc(Long id);

    Survey findFirstByOrderByIdAsc();

    Optional<Survey> findById(Long id);

    void deleteById(Long id);
}
