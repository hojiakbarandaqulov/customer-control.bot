package io.munkush.app.services;

import io.munkush.app.db.entities.Survey;
import io.munkush.app.db.repositories.SurveyAnswerRepository;
import io.munkush.app.db.repositories.SurveyRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@AllArgsConstructor
public class SurveyService {
    private final SurveyRepository repository;

    private SurveyAnswerRepository surveyAnswerRepository;

    public List<Survey> getSurveys() {
        return repository.findAll();
    }

    private final Map<Long, Survey> tempSurveys = new ConcurrentHashMap<>();

    public void tempSave(Long chatId, Survey survey) {
        tempSurveys.put(chatId, survey);
    }

    public Survey getTemp(Long chatId) {
        return tempSurveys.get(chatId);
    }

    public void clearTemp(Long chatId) {
        tempSurveys.remove(chatId);
    }

    public void save(Survey survey) {
        repository.save(survey);
    }

    public Survey getById(Long id) {
        return repository.findById(id).orElseThrow();
    }

    @Transactional
    public void delete(Long id) {
        surveyAnswerRepository.deleteAllBySurveyId(id);
        repository.deleteById(id);
    }


    public List<Survey> findAllOrdered() {
        return repository.findAllByOrderByPositionAsc();
    }

    public Survey findFirstByIdGreaterThanOrderByIdAsc(Long id) {
        return repository.findFirstByIdGreaterThanOrderByIdAsc(id);
    }

    public Survey findFirstByOrderByIdAsc() {
        return repository.findFirstByOrderByIdAsc();
    }
}
