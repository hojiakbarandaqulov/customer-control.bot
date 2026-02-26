package io.munkush.app.services;

import io.munkush.app.db.entities.BotUser;
import io.munkush.app.db.entities.Survey;
import io.munkush.app.db.entities.SurveyAnswer;
import io.munkush.app.db.repositories.BotRepository;
import io.munkush.app.db.repositories.SurveyAnswerRepository;
import io.munkush.app.db.repositories.SurveyRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final BotRepository userRepo;
    private final SurveyRepository surveyRepo;
    private final SurveyAnswerRepository answerRepo;

    public byte[] generateExcelReport() {

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Survey Report");

            List<Survey> surveys = surveyRepo.findAllByOrderByPositionAsc();
            List<BotUser> users = userRepo.findAll();
            List<SurveyAnswer> answers = answerRepo.findAll();

            // =========================
            // ANSWER MAP (USER → SURVEY → ANSWER)
            // =========================
            Map<Long, Map<Long, String>> answerMap = new HashMap<>();

            for (SurveyAnswer answer : answers) {
                Long userId = answer.getUser().getChatId();
                Long surveyId = answer.getSurvey().getId();

                Map<Long, String> userAnswers = answerMap.get(userId);

                if (userAnswers == null) {
                    userAnswers = new HashMap<>();
                    answerMap.put(userId, userAnswers);
                }

                String value;

                if (answer.getAnswer() == null) {
                    value = "";
                } else {
                    value = answer.getAnswer();
                }

                userAnswers.put(surveyId, value);
            }

            int colCount = 3 + surveys.size();


            Row header = sheet.createRow(0);

            header.createCell(0).setCellValue("Chat ID");
            header.createCell(1).setCellValue("Region");
            header.createCell(2).setCellValue("Created Date");

            int colIdx = 3;
            for (Survey survey : surveys) {
                header.createCell(colIdx++)
                        .setCellValue(survey.getPosition() + ") " + survey.getQuestionUZ());
            }

            // =========================
            // DATA
            // =========================
            int rowIdx = 1;

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            for (BotUser user : users) {

                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(user.getChatId());
                row.createCell(1).setCellValue(user.getRegion() == null ? "" : user.getRegion());
                row.createCell(2)
                        .setCellValue(LocalDateTime.now().format(formatter));

                Map<Long, String> userAnswers =
                        answerMap.getOrDefault(user.getChatId(), new HashMap<>());

                colIdx = 3;

                for (Survey survey : surveys) {

                    String ans =
                            userAnswers.getOrDefault(survey.getId(), "");

                    row.createCell(colIdx++).setCellValue(ans);
                }
            }

            for (int i = 0; i < colCount; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Excel generation failed", e);
        }
    }
}
