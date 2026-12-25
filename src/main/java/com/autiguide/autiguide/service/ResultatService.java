
package com.autiguide.autiguide.service;

import com.autiguide.autiguide.dto.ReponseRequestDTO;
import com.autiguide.autiguide.dto.ResultatDetailDTO;
import com.autiguide.autiguide.entity.*;
import com.autiguide.autiguide.repository.*;
import com.autiguide.autiguide.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResultatService {

    private final ResultatRepository resultatRepository;
    private final PlanPersonnaliseRepository planRepository;
    private final EnfantRepository enfantRepository;
    private final QuestionnaireRepository questionnaireRepository;
    private final QuestionRepository questionRepository;
    private final ReponseRepository reponseRepository;
    private final ClaudeAIService claudeAIService;

    // Calculer et sauvegarder un résultat
    @Transactional
    public Resultat calculerEtSauvegarder(
            Long enfantId,
            Long questionnaireId,
            List<ReponseRequestDTO> reponses,
            Integer age) {

        // 1. Récupérer l'enfant
        Enfant enfant = enfantRepository.findById(enfantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Enfant", enfantId));

        // 2. Récupérer le questionnaire
        Questionnaire questionnaire = questionnaireRepository
                .findById(questionnaireId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Questionnaire", questionnaireId));

        // 3. Récupérer les questions depuis MySQL
        List<Question> questions =
                questionRepository.findByQuestionnaire_IdOrderByOrdreAsc(
                        questionnaireId
                );

        if (questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException(
                    "Aucune question trouvée pour ce questionnaire."
            );
        }

        // 4. Vérifier les réponses reçues
        if (reponses == null ||
                reponses.isEmpty() ||
                reponses.stream().anyMatch(r ->
                        r == null ||
                        r.getQuestionId() == null ||
                        r.getValeur() == null)) {

            throw new IllegalArgumentException(
                    "Les réponses envoyées sont invalides."
            );
        }

        // 5. Vérifier que toutes les questions ont une réponse
        if (reponses.size() != questions.size()) {
            throw new IllegalArgumentException(
                    "Le nombre de réponses ne correspond pas au questionnaire."
            );
        }

        Map<Long, Question> questionsMap = questions.stream()
                .collect(Collectors.toMap(
                        Question::getId,
                        Function.identity()
                ));

        // 6. Vérifier les identifiants et les règles de score
        for (ReponseRequestDTO reponse : reponses) {

            Question question = questionsMap.get(reponse.getQuestionId());

            if (question == null) {
                throw new IllegalArgumentException(
                        "Une question envoyée n'appartient pas à ce questionnaire."
                );
            }

            if (question.getCategorie() == null ||
                    question.getCategorie().isBlank() ||
                    question.getReponseARisque() == null) {

                throw new IllegalArgumentException(
                        "La catégorie ou la règle de score manque pour la question ID : "
                                + question.getId()
                );
            }
        }

        // Vérifier les doublons de questions
        long nombreQuestionsUniques = reponses.stream()
                .map(ReponseRequestDTO::getQuestionId)
                .distinct()
                .count();

        if (nombreQuestionsUniques != questions.size()) {
            throw new IllegalArgumentException(
                    "Certaines questions sont répétées ou manquantes."
            );
        }

        // 7. Déterminer l'âge
        int ageEnfant = (age != null)
                ? age
                : enfant.calculerAge();

        log.info("Âge de l'enfant : {}", ageEnfant);

        // 8. Calculer le score global selon la règle de chaque question
        int score = 0;

        for (ReponseRequestDTO reponse : reponses) {

            Question question = questionsMap.get(reponse.getQuestionId());

            if (reponse.getValeur().equals(question.getReponseARisque())) {
                score++;
            }
        }

        log.info("Score calculé : {}/{}", score, questions.size());

        // 9. Classifier le niveau de risque
        NiveauRisque niveau = classifierRisqueParTranche(
                score,
                ageEnfant
        );

        log.info("Niveau de risque : {}", niveau);

        // 10. Créer et sauvegarder le résultat
        Resultat resultat = new Resultat();

        resultat.setEnfant(enfant);
        resultat.setQuestionnaire(questionnaire);
        resultat.setScore(score);
        resultat.setNiveauRisque(niveau);
        resultat.setDateEvaluation(LocalDate.now());

        Resultat resultatEnregistre = resultatRepository.saveAndFlush(resultat);

        log.info("Résultat sauvegardé avec ID : {}", resultatEnregistre.getId());

        // 11. Sauvegarder et forcer l'écriture des réponses liées au résultat
        List<Reponse> reponsesEnregistrees = reponses.stream()
                .map(reponseDTO -> {
                    Question question = questionsMap.get(reponseDTO.getQuestionId());
                    Reponse reponse = new Reponse();
                    reponse.setQuestion(question);
                    reponse.setResultat(resultatEnregistre);
                    reponse.setValeur(reponseDTO.getValeur());
                    reponse.setDateReponse(LocalDate.now());
                    return reponse;
                })
                .collect(Collectors.toList());
        reponseRepository.saveAllAndFlush(reponsesEnregistrees);

        log.info("Réponses sauvegardées pour le résultat ID : {}",
                resultatEnregistre.getId());

        // 12. Préparer les données pour Claude AI
        List<String> textesQuestions = questions.stream()
                .map(Question::getContenu)
                .collect(Collectors.toList());

        Map<Long, Boolean> reponsesMap = reponses.stream()
                .collect(Collectors.toMap(
                        ReponseRequestDTO::getQuestionId,
                        ReponseRequestDTO::getValeur
                ));

        List<Boolean> valeursReponses = questions.stream()
                .map(q -> reponsesMap.get(q.getId()))
                .collect(Collectors.toList());

        // 13. Générer le plan IA
        String contenuPlan = claudeAIService.genererPlanPersonnalise(
                resultatEnregistre,
                textesQuestions,
                valeursReponses,
                ageEnfant
        );

        // 14. Créer le plan personnalisé
        String tranche = determinerTranche(ageEnfant);

        PlanPersonnalise plan = new PlanPersonnalise();

        plan.setResultat(resultatEnregistre);
        plan.setTitre(
                "Plan d'accompagnement - " + tranche + " - Niveau " + niveau
        );
        plan.setDescription(contenuPlan);
        plan.setObjectifs(
                "Plan généré par IA pour tranche " + tranche
        );
        plan.setDateGeneration(LocalDate.now());

        planRepository.save(plan);

        log.info("Plan sauvegardé pour résultat : {}", resultatEnregistre.getId());

        return resultatEnregistre;
    }

    // Consulter les résultats d'un enfant
    public List<Resultat> consulterResultats(Long enfantId) {

        return resultatRepository
                .findByEnfantIdOrderByDateEvaluationDesc(enfantId);
    }

    // Consulter les résultats avec les scores par catégorie
    @Transactional(readOnly = true)
    public List<ResultatDetailDTO> consulterResultatsAvecDetails(
            Long enfantId) {

        List<Resultat> resultats = consulterResultats(enfantId);

        return resultats.stream()
                .map(resultat -> {

                    List<Reponse> reponses =
                            reponseRepository.findByResultat_IdOrderByIdAsc(
                                    resultat.getId()
                            );

                    Integer communication = calculerScoreCategorie(
                            reponses, "COMMUNICATION"
                    );

                    Integer social = calculerScoreCategorie(
                            reponses, "SOCIAL"
                    );

                    Integer comportement = calculerScoreCategorie(
                            reponses, "COMPORTEMENT"
                    );

                    return new ResultatDetailDTO(
                            resultat.getId(),
                            resultat.getEnfant().getId(),
                            resultat.getScore(),
                            resultat.getNiveauRisque().name(),
                            resultat.getDateEvaluation(),
                            communication,
                            social,
                            comportement
                    );
                })
                .collect(Collectors.toList());
    }

    // Calculer un indicateur de 0 à 10 pour une catégorie
    private Integer calculerScoreCategorie(
            List<Reponse> reponses,
            String categorie) {

        List<Reponse> reponsesCategorie = reponses.stream()
                .filter(r -> r.getQuestion() != null)
                .filter(r -> r.getValeur() != null)
                .filter(r -> r.getQuestion().getCategorie() != null)
                .filter(r -> categorie.equalsIgnoreCase(
                        r.getQuestion().getCategorie().trim()
                ))
                .filter(r -> r.getQuestion().getReponseARisque() != null)
                .collect(Collectors.toList());

        if (reponsesCategorie.isEmpty()) {
            return null;
        }

        long reponsesARisque = reponsesCategorie.stream()
                .filter(r -> r.getValeur().equals(
                        r.getQuestion().getReponseARisque()
                ))
                .count();

        double scorePositif =
                (double) (reponsesCategorie.size() - reponsesARisque)
                        / reponsesCategorie.size() * 10;

        return (int) Math.round(scorePositif);
    }

    // Consulter le plan personnalisé
    public PlanPersonnalise consulterPlan(Long resultatId) {

        return planRepository.findByResultatId(resultatId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "PlanPersonnalise",
                                resultatId
                        ));
    }

    // Classification selon la tranche d'âge
    private NiveauRisque classifierRisqueParTranche(
            int score,
            int age) {

        if (age < 3) {

            if (score <= 2) return NiveauRisque.FAIBLE;
            if (score <= 5) return NiveauRisque.MOYEN;

            return NiveauRisque.ELEVE;

        } else if (age < 7) {

            if (score <= 3) return NiveauRisque.FAIBLE;
            if (score <= 6) return NiveauRisque.MOYEN;

            return NiveauRisque.ELEVE;

        } else {

            if (score <= 2) return NiveauRisque.FAIBLE;
            if (score <= 5) return NiveauRisque.MOYEN;

            return NiveauRisque.ELEVE;
        }
    }

    // Déterminer la tranche d'âge
    public static String determinerTranche(int age) {

        if (age < 3) {
            return "Nourrisson 0-3 ans";
        }

        if (age < 7) {
            return "Préscolaire 3-7 ans";
        }

        return "Scolaire 7-12 ans";
    }
}
