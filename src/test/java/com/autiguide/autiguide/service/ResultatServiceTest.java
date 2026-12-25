package com.autiguide.autiguide.service;

import com.autiguide.autiguide.dto.ReponseRequestDTO;
import com.autiguide.autiguide.dto.ResultatDetailDTO;
import com.autiguide.autiguide.entity.Enfant;
import com.autiguide.autiguide.entity.PlanPersonnalise;
import com.autiguide.autiguide.entity.Question;
import com.autiguide.autiguide.entity.Questionnaire;
import com.autiguide.autiguide.entity.Reponse;
import com.autiguide.autiguide.entity.Resultat;
import com.autiguide.autiguide.repository.EnfantRepository;
import com.autiguide.autiguide.repository.PlanPersonnaliseRepository;
import com.autiguide.autiguide.repository.QuestionRepository;
import com.autiguide.autiguide.repository.QuestionnaireRepository;
import com.autiguide.autiguide.repository.ReponseRepository;
import com.autiguide.autiguide.repository.ResultatRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResultatServiceTest {

    @Mock
    private ResultatRepository resultatRepository;
    @Mock
    private PlanPersonnaliseRepository planRepository;
    @Mock
    private EnfantRepository enfantRepository;
    @Mock
    private QuestionnaireRepository questionnaireRepository;
    @Mock
    private QuestionRepository questionRepository;
    @Mock
    private ReponseRepository reponseRepository;
    @Mock
    private ClaudeAIService claudeAIService;

    @InjectMocks
    private ResultatService resultatService;

    @Test
    void enregistreLesReponsesLieesEtCalculeLesScoresParCategorie() {
        Enfant enfant = new Enfant();
        enfant.setId(1L);

        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(2L);

        Question communicationQuestion = new Question();
        communicationQuestion.setId(10L);
        communicationQuestion.setContenu("Question communication");
        communicationQuestion.setOrdre(1);
        communicationQuestion.setCategorie("COMMUNICATION");
        communicationQuestion.setReponseARisque(true);

        Question socialQuestion = new Question();
        socialQuestion.setId(11L);
        socialQuestion.setContenu("Question sociale");
        socialQuestion.setOrdre(2);
        socialQuestion.setCategorie("SOCIAL");
        socialQuestion.setReponseARisque(false);

        List<Question> questions = List.of(communicationQuestion, socialQuestion);
        List<Reponse> persistedResponses = new ArrayList<>();

        when(enfantRepository.findById(1L)).thenReturn(Optional.of(enfant));
        when(questionnaireRepository.findById(2L)).thenReturn(Optional.of(questionnaire));
        when(questionRepository.findByQuestionnaire_IdOrderByOrdreAsc(2L))
                .thenReturn(questions);
        when(resultatRepository.saveAndFlush(any(Resultat.class)))
                .thenAnswer(invocation -> {
                    Resultat resultat = invocation.getArgument(0);
                    resultat.setId(100L);
                    return resultat;
                });
        when(reponseRepository.saveAllAndFlush(anyList()))
                .thenAnswer(invocation -> {
                    List<Reponse> reponses = invocation.getArgument(0);
                    persistedResponses.addAll(reponses);
                    return reponses;
                });
        when(claudeAIService.genererPlanPersonnalise(
                any(Resultat.class), anyList(), anyList(), anyInt()))
                .thenReturn("Plan de test");
        when(planRepository.save(any(PlanPersonnalise.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Resultat resultat = resultatService.calculerEtSauvegarder(
                1L,
                2L,
                List.of(
                        new ReponseRequestDTO(10L, false),
                        new ReponseRequestDTO(11L, false)
                ),
                4
        );

        assertEquals(2, persistedResponses.size());
        assertEquals(100L, resultat.getId());
        assertEquals(10L, persistedResponses.get(0).getQuestion().getId());
        assertEquals(100L, persistedResponses.get(0).getResultat().getId());
        assertEquals(false, persistedResponses.get(0).getValeur());
        assertEquals(11L, persistedResponses.get(1).getQuestion().getId());
        assertEquals(100L, persistedResponses.get(1).getResultat().getId());

        when(resultatRepository.findByEnfantIdOrderByDateEvaluationDesc(1L))
                .thenReturn(List.of(resultat));
        when(reponseRepository.findByResultat_IdOrderByIdAsc(100L))
                .thenReturn(persistedResponses);

        List<ResultatDetailDTO> details =
                resultatService.consulterResultatsAvecDetails(1L);

        assertEquals(10, details.get(0).getCommunicationLevel());
        assertEquals(0, details.get(0).getSocialScore());
    }
}
