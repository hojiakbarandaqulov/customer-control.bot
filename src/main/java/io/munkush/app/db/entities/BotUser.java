package io.munkush.app.db.entities;

import io.munkush.app.enums.AdminState;
import io.munkush.app.enums.UserState;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bot_users")
public class BotUser {
    @Id
    private Long chatId;

    @Enumerated(EnumType.STRING)
    private UserState state;
    private Long editingSurveyId;
    @Enumerated(EnumType.STRING)
    private AdminState adminState;
    private String language;
    private String region;

    @ManyToOne
    @JoinColumn(name = "current_survey_id")
    private Survey currentSurvey;

    @OneToMany(mappedBy = "user", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<SurveyAnswer> answers;

    private LocalDateTime createdAt;

}
