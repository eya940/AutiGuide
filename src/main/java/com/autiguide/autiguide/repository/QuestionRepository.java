
package com.autiguide.autiguide.repository;

import com.autiguide.autiguide.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByQuestionnaire_IdOrderByOrdreAsc(Long questionnaireId);

    List<Question> findByQuestionnaireIdOrderByOrdreAsc(Long questionnaireId);
}
