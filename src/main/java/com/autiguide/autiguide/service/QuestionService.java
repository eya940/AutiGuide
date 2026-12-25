
package com.autiguide.autiguide.service;

import com.autiguide.autiguide.entity.Question;
import com.autiguide.autiguide.entity.Questionnaire;
import com.autiguide.autiguide.repository.QuestionRepository;
import com.autiguide.autiguide.repository.QuestionnaireRepository;
import com.autiguide.autiguide.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionnaireRepository questionnaireRepository;

    // Ajouter une seule question
    public Question sauvegarder(Long questionnaireId, Question question) {

        Questionnaire questionnaire = questionnaireRepository.findById(questionnaireId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Questionnaire", questionnaireId));

        question.setQuestionnaire(questionnaire);

        return questionRepository.save(question);
    }

    // Ajouter toutes les questions d'un questionnaire
    @Transactional
    public List<Question> sauvegarderToutes(
            Long questionnaireId,
            List<Question> nouvellesQuestions) {

        Questionnaire questionnaire = questionnaireRepository.findById(questionnaireId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Questionnaire", questionnaireId));

        // Supprimer les anciennes questions
        List<Question> anciennes =
                questionRepository.findByQuestionnaireIdOrderByOrdreAsc(questionnaireId);

        questionRepository.deleteAll(anciennes);

        // Préparer les nouvelles questions
        for (int i = 0; i < nouvellesQuestions.size(); i++) {

            Question question = nouvellesQuestions.get(i);

            // Générer un nouvel identifiant
            question.setId(null);

            // Associer la question au questionnaire
            question.setQuestionnaire(questionnaire);

            // Définir l'ordre automatiquement si nécessaire
            if (question.getOrdre() <= 0) {
                question.setOrdre(i + 1);
            }
        }

        return questionRepository.saveAll(nouvellesQuestions);
    }

    // Trouver une question par son identifiant
    public Question trouverParId(Long id) {

        return questionRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Question", id));
    }

    // Récupérer les questions d'un questionnaire
    public List<Question> trouverParQuestionnaire(Long questionnaireId) {

        return questionRepository.findByQuestionnaireIdOrderByOrdreAsc(questionnaireId);
    }

    // Modifier une question
    public Question modifier(Long id, Question qModifiee) {

        Question question = trouverParId(id);

        question.setContenu(qModifiee.getContenu());
        question.setOrdre(qModifiee.getOrdre());
        question.setCategorie(qModifiee.getCategorie());
        question.setReponseARisque(qModifiee.getReponseARisque());

        return questionRepository.save(question);
    }

    // Supprimer une question
    public void supprimer(Long id) {

        Question question = trouverParId(id);

        questionRepository.delete(question);
    }
}
