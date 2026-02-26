package io.munkush.app.db.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

import static io.munkush.app.utils.Messages.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "surveys")
public class Survey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String questionUZ;
    private String questionRU;
    private Integer position;

    @OneToMany(mappedBy = "survey")
    @Builder.Default
    private List<SurveyAnswer> answers = new java.util.ArrayList<>();


    public String getQuestionByLanguage(String language) {
        return switch (language.toLowerCase()) {
            case "uz" -> position + ") " + questionUZ;
            default -> position + ") " + questionRU;
        };
    }
}
