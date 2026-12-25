
package com.autiguide.autiguide.service;

import com.autiguide.autiguide.entity.NiveauRisque;
import com.autiguide.autiguide.entity.Resultat;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ClaudeAIService {

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    // =========================================================
    // 1. PLAN PERSONNALISE
    // =========================================================

    public String genererPlanPersonnalise(
            Resultat resultat,
            List<String> questions,
            List<Boolean> reponses,
            int age) {

        int score = resultat.getScore();
        NiveauRisque niveau = resultat.getNiveauRisque();

        StringBuilder reponsesFormatees = new StringBuilder();

        for (int i = 0; i < questions.size(); i++) {
            reponsesFormatees
                    .append("- ")
                    .append(questions.get(i))
                    .append(" → ")
                    .append(reponses.get(i) ? "Oui" : "Non")
                    .append("\n");
        }

        String prompt = construirePromptPlan(
                age, score, niveau, reponsesFormatees.toString()
        );

        log.info("Génération plan IA - âge:{} score:{} niveau:{}",
                age, score, niveau);

        return appellerGemini(prompt);
    }

    public String genererPlanPersonnalise(
            Resultat resultat,
            List<String> questions,
            List<Boolean> reponses) {

        int age = resultat.getEnfant().calculerAge();

        return genererPlanPersonnalise(
                resultat, questions, reponses, age
        );
    }

    private String construirePromptPlan(
            int age, int score, NiveauRisque niveau, String reponses) {

        String trancheLabel = determinerTrancheAge(age);

        String focusSpecifique;

        if (age < 3) {
            focusSpecifique = """
                    Stimulation sensorielle, attachement,
                    développement moteur, premiers mots,
                    routines simples et jeux sensoriels.
                    """;
        } else if (age < 7) {
            focusSpecifique = """
                    Jeu symbolique, langage oral,
                    gestion des émotions, socialisation,
                    routines visuelles et activités adaptées.
                    """;
        } else {
            focusSpecifique = """
                    Habiletés sociales, conversations,
                    communication, autonomie scolaire,
                    organisation, règles sociales,
                    gestion du stress et des émotions.
                    """;
        }

        return """
                Tu es un assistant d'accompagnement des enfants.

                PROFIL DE L'ENFANT :
                - Âge : %d ans
                - Tranche : %s
                - Score : %d
                - Niveau : %s

                Réponses :
                %s

                IMPORTANT :
                Adapte strictement les activités à l'âge réel.
                Ne propose jamais des activités pour bébé
                à un enfant de 7 ans ou plus.
                Ne présente jamais le score comme un diagnostic.

                DOMAINES À PRIVILÉGIER :
                %s

                Génère un plan structuré avec les sections suivantes :

                📊 1. ANALYSE SIMPLE ET CLAIRE
                - Points de vigilance
                - Points positifs

                🏠 2. CONSEILS PRATIQUES À LA MAISON
                - Organisation de la journée
                - Communication
                - Gestion des difficultés

                🎯 3. ACTIVITÉS ADAPTÉES À L'ÂGE (%d ans)
                Donne 4 activités avec :
                - Nom
                - Objectif
                - Étapes
                - Durée

                👥 4. INTERACTION SOCIALE
                - Exercices sociaux
                - Exemples de dialogue

                🏫 5. CONSEILS POUR L'ÉCOLE
                - Collaboration avec l'enseignant
                - Aménagements possibles

                🚨 6. PLAN D'ACTION EN CAS DE DIFFICULTÉ
                - Étapes concrètes
                - Techniques de calme

                📅 7. MINI PLANNING HEBDOMADAIRE
                - Activités de la semaine
                - Temps de repos
                - Activités du weekend

                Utilise un français simple, bienveillant et concret.

                Termine par :
                Ce plan est un outil d'accompagnement.
                Il ne remplace pas un diagnostic médical.
                Consultez un professionnel de santé spécialisé.
                """.formatted(
                age, trancheLabel, score, niveau,
                reponses, focusSpecifique, age
        );
    }

    // =========================================================
    // 2. CONSEILS DU SUIVI JOURNALIER
    // =========================================================

    public String genererConseilsSuivi(
            int score,
            NiveauRisque niveau,
            int age,
            int sommeil,
            int comportement,
            int communication,
            int crises) {

        String tranche = determinerTrancheAge(age);
        String focusAge = determinerFocusSuivi(age);

        String prompt = """
                Tu es un assistant spécialisé dans
                l'accompagnement quotidien des enfants.

                TYPE DE DEMANDE : SUIVI_QUOTIDIEN

                PROFIL DE L'ENFANT :
                - Âge réel : %d ans
                - Tranche d'âge : %s
                - Score : %d
                - Niveau : %s

                INDICATEURS DU JOUR :
                - Sommeil : %d/5
                - Comportement : %d/5
                - Communication : %d/5
                - Nombre de crises : %d

                FOCUS ADAPTÉ À L'ÂGE :
                %s

                RÈGLES OBLIGATOIRES :
                - Respecte strictement l'âge réel de l'enfant.
                - Si l'enfant a 7 ans ou plus,
                  utilise toujours "votre enfant".
                - Ne dis jamais "votre bébé" pour un enfant
                  de 7 ans ou plus.
                - Ne propose aucune activité 0-3 ans
                  à un enfant de 7 ans ou plus.
                - Les conseils doivent être concrets et adaptés
                  à la vie scolaire et familiale.
                - Ne présente pas ces observations comme un diagnostic.

                GÉNÈRE EN FRANÇAIS :

                📊 1. ANALYSE DE LA JOURNÉE
                - Points positifs
                - Points à améliorer

                🏠 2. CONSEILS IMMÉDIATS
                - Trois conseils pratiques adaptés à l'âge

                🌙 3. ROUTINE DU SOIR
                - Conseils adaptés à l'âge

                🎯 4. ACTIVITÉS POUR DEMAIN
                - Trois activités adaptées à l'âge
                - Objectif et durée de chaque activité

                ❤️ 5. MESSAGE D'ENCOURAGEMENT
                - Message positif pour les parents

                Utilise des emojis et un ton chaleureux.
                """.formatted(
                age, tranche, score, niveau,
                sommeil, comportement, communication, crises,
                focusAge
        );

        log.info(
                "Génération conseils suivi - âge:{} tranche:{} score:{}",
                age, tranche, score
        );

        return appellerGemini(prompt);
    }

    public String genererConseilsSuivi(
            int score,
            NiveauRisque niveau,
            int sommeil,
            int comportement,
            int communication,
            int crises) {

        // Compatibilité avec l'ancien code.
        // L'âge réel doit être transmis par le service appelant.
        return genererConseilsSuivi(
                score, niveau, 3,
                sommeil, comportement, communication, crises
        );
    }

    private String determinerFocusSuivi(int age) {

        if (age < 3) {
            return """
                    Nourrisson 0-3 ans :
                    sommeil, routines, stimulation sensorielle,
                    développement moteur.
                    """;
        }

        if (age < 7) {
            return """
                    Préscolaire 3-6 ans :
                    émotions, jeu symbolique,
                    communication, socialisation.
                    """;
        }

        return """
                Scolaire 7-12 ans :
                autonomie, règles sociales,
                école, organisation,
                gestion du stress et des émotions.
                """;
    }

    // =========================================================
    // 3. GENERATION DES QUESTIONS IA
    // =========================================================

    public String genererQuestionsIA(int ageEnfant) {

        String trancheAge = determinerTrancheAge(ageEnfant);

        String prompt = """
                Tu es un assistant spécialisé dans
                la création de questions adaptées à l'âge.

                Génère exactement 10 questions pour
                un enfant de %d ans (%s).

                Règles :
                - Réponse Oui ou Non uniquement.
                - Langage simple pour les parents.
                - Couvrir communication, social,
                  comportements répétitifs et sensorialité.

                Réponds UNIQUEMENT en JSON valide :

                [
                  {
                    "ordre": 1,
                    "contenu": "Question ?",
                    "domaine": "communication"
                  }
                ]
                """.formatted(ageEnfant, trancheAge);

        log.info("Génération questions IA pour âge {} ans", ageEnfant);

        return appellerGemini(prompt);
    }

    // =========================================================
    // 4. APPEL API GEMINI
    // =========================================================

    private String appellerGemini(String prompt) {

        try {
            if (geminiApiKey == null || geminiApiKey.isBlank()) {
                log.warn("Clé Gemini non configurée : utilisation du plan de secours");
                return mockReponse(prompt);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(
                                    Map.of("text", prompt)
                            ))
                    )
            );

            String url = geminiApiUrl + "?key=" + geminiApiKey;

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    Map.class
            );

            if (response.getBody() == null) {
                throw new IllegalStateException(
                        "Réponse Gemini vide"
                );
            }

            List<Map> candidates =
                    (List<Map>) response.getBody().get("candidates");

            if (candidates == null || candidates.isEmpty()) {
                throw new IllegalStateException(
                        "Aucune réponse Gemini disponible"
                );
            }

            Map content = (Map) candidates.get(0).get("content");

            if (content == null) {
                throw new IllegalStateException(
                        "Contenu Gemini introuvable"
                );
            }

            List<Map> parts = (List<Map>) content.get("parts");

            if (parts == null || parts.isEmpty()) {
                throw new IllegalStateException(
                        "Texte Gemini introuvable"
                );
            }

            String texte = parts.get(0).get("text").toString();

            log.info("Réponse Gemini reçue avec succès");

            return texte;

        } catch (Exception e) {

            log.error("Erreur Gemini API : {}", e.getMessage(), e);

            return mockReponse(prompt);
        }
    }

    // =========================================================
    // 5. REPONSES MOCK SI GEMINI EST INDISPONIBLE
    // =========================================================

    private String mockReponse(String prompt) {

        // Questions JSON
        if (prompt.contains("JSON")) {
            return """
                    [
                      {"ordre":1,"contenu":"Votre enfant établit-il un contact visuel ?","domaine":"communication"},
                      {"ordre":2,"contenu":"Répond-il quand on l'appelle par son prénom ?","domaine":"communication"},
                      {"ordre":3,"contenu":"Pointe-t-il du doigt pour montrer quelque chose ?","domaine":"social"},
                      {"ordre":4,"contenu":"Joue-t-il à faire semblant ?","domaine":"social"},
                      {"ordre":5,"contenu":"S'intéresse-t-il aux autres enfants ?","domaine":"social"},
                      {"ordre":6,"contenu":"Imite-t-il les gestes des autres ?","domaine":"communication"},
                      {"ordre":7,"contenu":"A-t-il des comportements répétitifs ?","domaine":"comportement"},
                      {"ordre":8,"contenu":"Est-il hypersensible aux bruits ou textures ?","domaine":"sensorialité"},
                      {"ordre":9,"contenu":"A-t-il un vocabulaire adapté à son âge ?","domaine":"communication"},
                      {"ordre":10,"contenu":"Comprend-il les consignes simples ?","domaine":"communication"}
                    ]
                    """;
        }

        // IMPORTANT : traiter le suivi avant le plan.
        if (prompt.contains("SUIVI_QUOTIDIEN")) {

            if (prompt.contains("Scolaire (7-12 ans)")) {
                return """
                        📊 1. ANALYSE DE LA JOURNÉE

                        Votre enfant a vécu une journée qui mérite
                        une observation bienveillante.

                        Points positifs :
                        • Les observations quotidiennes permettent
                          de mieux comprendre ses besoins.
                        • Chaque progrès mérite d'être valorisé.

                        Points à améliorer :
                        • Observer les habitudes de sommeil.
                        • Identifier les situations difficiles.

                        🏠 2. CONSEILS IMMÉDIATS

                        • Félicitez votre enfant pour ses efforts.
                        • Donnez des consignes courtes et claires.
                        • Prévoyez une pause calme après l'école.

                        🌙 3. ROUTINE DU SOIR

                        • Préparez les affaires scolaires ensemble.
                        • Gardez un horaire régulier pour le coucher.
                        • Proposez une activité calme avant de dormir.

                        🎯 4. ACTIVITÉS POUR DEMAIN

                        Activité 1 : Jeu de société
                        • Objectif : attendre son tour.
                        • Durée : 15 à 20 minutes.

                        Activité 2 : Journal des émotions
                        • Objectif : reconnaître et exprimer ses émotions.
                        • Durée : 10 minutes.

                        Activité 3 : Puzzle ou construction
                        • Objectif : concentration et résolution de problèmes.
                        • Durée : 20 minutes.

                        ❤️ 5. MESSAGE D'ENCOURAGEMENT

                        Chaque petit progrès compte.
                        Continuez à accompagner votre enfant
                        avec patience et bienveillance.

                        Ces conseils sont éducatifs et ne remplacent
                        pas l'avis d'un professionnel de santé.
                        """;
            }

            if (prompt.contains("Préscolaire (3-7 ans)")) {
                return """
                        📊 1. ANALYSE DE LA JOURNÉE

                        Votre enfant a besoin d'un accompagnement
                        adapté à son développement.

                        🏠 2. CONSEILS IMMÉDIATS

                        • Encouragez les demandes avec des mots simples.
                        • Valorisez les efforts et les interactions.
                        • Prévenez votre enfant avant les transitions.

                        🌙 3. ROUTINE DU SOIR

                        • Gardez un rituel régulier.
                        • Lisez une petite histoire ensemble.

                        🎯 4. ACTIVITÉS POUR DEMAIN

                        • Jeu de construction : 15 minutes.
                        • Jeu de reconnaissance des émotions : 10 minutes.
                        • Jeu de tour de rôle : 15 minutes.

                        ❤️ 5. MESSAGE D'ENCOURAGEMENT

                        Chaque progrès compte. Encouragez votre enfant
                        avec patience et bienveillance.

                        Ces conseils ne remplacent pas un avis médical.
                        """;
            }

            return """
                    📊 1. ANALYSE DE LA JOURNÉE

                    Votre bébé a besoin d'une observation douce
                    et adaptée à son âge.

                    🏠 2. CONSEILS IMMÉDIATS

                    • Maintenez une routine régulière.
                    • Parlez doucement à votre bébé.
                    • Proposez des interactions adaptées.

                    🌙 3. ROUTINE DU SOIR

                    • Respectez les habitudes de sommeil.
                    • Privilégiez un environnement calme.

                    🎯 4. ACTIVITÉS POUR DEMAIN

                    • Jeu du miroir.
                    • Chansons et gestes simples.
                    • Exploration sensorielle adaptée.

                    ❤️ 5. MESSAGE D'ENCOURAGEMENT

                    Chaque interaction compte.

                    Ces conseils ne remplacent pas un avis médical.
                    """;
        }

        // Plan personnalisé scolaire
        if (prompt.contains("Scolaire") || prompt.contains("7-12")) {
            return """
                    📊 1. ANALYSE SIMPLE ET CLAIRE

                    Votre enfant mérite un accompagnement
                    adapté à son âge et à ses besoins.

                    Points positifs :
                    • Valorisez ses centres d'intérêt.
                    • Encouragez ses efforts et ses progrès.

                    Points de vigilance :
                    • Observez les interactions sociales.
                    • Repérez les difficultés lors des changements.

                    🏠 2. CONSEILS PRATIQUES À LA MAISON

                    • Utilisez un planning visuel.
                    • Annoncez les changements à l'avance.
                    • Encouragez l'autonomie dans les routines.

                    🎯 3. ACTIVITÉS ADAPTÉES (7-12 ans)

                    • Jeux de société pour attendre son tour.
                    • Journal des émotions.
                    • Puzzle collaboratif.
                    • Jeux de rôle pour les conversations.

                    👥 4. INTERACTION SOCIALE

                    • Entraînez les formules de politesse.
                    • Organisez des activités en petit groupe.

                    🏫 5. CONSEILS POUR L'ÉCOLE

                    • Collaborez avec l'enseignant.
                    • Utilisez des consignes claires.
                    • Prévoyez des pauses si nécessaire.

                    🚨 6. PLAN D'ACTION

                    • Restez calme.
                    • Réduisez les stimulations.
                    • Laissez à l'enfant le temps de retrouver son calme.

                    📅 7. PLANNING HEBDOMADAIRE

                    Alternez école, repos, jeux, activités sociales
                    et moments en famille.

                    Ce plan est un outil d'accompagnement.
                    Il ne remplace pas un diagnostic médical.
                    """;
        }

        // Plan personnalisé préscolaire
        if (prompt.contains("Préscolaire") || prompt.contains("3-7")) {
            return """
                    📊 1. ANALYSE SIMPLE ET CLAIRE

                    Votre enfant mérite un accompagnement bienveillant.

                    🏠 2. CONSEILS PRATIQUES À LA MAISON

                    • Utilisez un planning visuel.
                    • Annoncez les transitions.
                    • Encouragez l'expression des émotions.

                    🎯 3. ACTIVITÉS ADAPTÉES (3-7 ans)

                    • Jeu symbolique.
                    • Livre des émotions.
                    • Jeu de construction.

                    👥 4. INTERACTION SOCIALE

                    • Encouragez les jeux à deux.
                    • Pratiquez les formules sociales.

                    🏫 5. CONSEILS POUR L'ÉCOLE

                    • Échangez avec l'enseignant.
                    • Prévoyez un espace calme.

                    🚨 6. EN CAS DE DIFFICULTÉ

                    • Restez calme.
                    • Réduisez les stimulations.
                    • Laissez du temps à l'enfant.

                    📅 7. PLANNING HEBDOMADAIRE

                    Alternez activités, repos et jeux en famille.

                    Ces conseils ne remplacent pas un avis médical.
                    """;
        }

        // Plan personnalisé 0-3 ans
        return """
                📊 1. ANALYSE SIMPLE ET CLAIRE

                Votre bébé mérite un accompagnement doux
                et adapté à son âge.

                🏠 2. CONSEILS PRATIQUES À LA MAISON

                • Maintenez des routines régulières.
                • Encouragez les interactions adaptées.

                🎯 3. ACTIVITÉS ADAPTÉES (0-3 ans)

                • Jeu du miroir.
                • Chansons avec gestes.
                • Jeux sensoriels adaptés.

                👥 4. INTERACTION SOCIALE

                • Encouragez les interactions quotidiennes.

                🏫 5. CONSEILS POUR LA CRÈCHE

                • Échangez avec les professionnels.

                🚨 6. EN CAS DE DIFFICULTÉ

                • Restez calme et rassurant.

                📅 7. PLANNING HEBDOMADAIRE

                Alternez jeux, repos et routines.

                Ces conseils ne remplacent pas un avis médical.
                """;
    }

    // =========================================================
    // 6. DETERMINER LA TRANCHE D'AGE
    // =========================================================

    private String determinerTrancheAge(int age) {

        if (age < 3) {
            return "Nourrisson/Petite enfance (0-3 ans)";
        }

        if (age < 7) {
            return "Préscolaire (3-7 ans)";
        }

        return "Scolaire (7-12 ans)";
    }
}
