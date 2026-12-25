
package com.autiguide.autiguide.controller;

import com.autiguide.autiguide.dto.AIResponse;
import com.autiguide.autiguide.dto.CalculerResultatRequest;
import com.autiguide.autiguide.dto.ResultatDetailDTO;
import com.autiguide.autiguide.entity.PlanPersonnalise;
import com.autiguide.autiguide.entity.Resultat;
import com.autiguide.autiguide.service.ResultatService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resultat")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ResultatAIController {

    private final ResultatService resultatService;

    // Calculer le résultat et générer le plan personnalisé
    @PostMapping("/calculer")
    public ResponseEntity<AIResponse> calculerEtGenererPlan(
            @RequestBody CalculerResultatRequest request) {

        // Vérifier les données reçues
        if (request == null ||
                request.getEnfantId() == null ||
                request.getQuestionnaireId() == null ||
                request.getReponses() == null ||
                request.getReponses().isEmpty()) {

            return ResponseEntity.badRequest().build();
        }

        // Calculer et sauvegarder le résultat
        Resultat resultat = resultatService.calculerEtSauvegarder(
                request.getEnfantId(),
                request.getQuestionnaireId(),
                request.getReponses(),
                request.getAge()
        );

        // Récupérer le plan personnalisé
        PlanPersonnalise plan =
                resultatService.consulterPlan(resultat.getId());

        // Déterminer la tranche d'âge
        int ageEnfant = request.getAge() != null
                ? request.getAge()
                : resultat.getEnfant().calculerAge();

        String tranche =
                ResultatService.determinerTranche(ageEnfant);

        // Préparer la réponse
        AIResponse response = new AIResponse(
                resultat.getNiveauRisque().toString(),
                String.valueOf(resultat.getScore()),
                plan.getDescription(),
                "Score calculé et plan généré — Tranche : " + tranche
        );

        return ResponseEntity.ok(response);
    }

    // Consulter les résultats d'un enfant
    @GetMapping("/enfant/{enfantId}")
    public ResponseEntity<?> consulterResultats(
            @PathVariable Long enfantId) {

        return ResponseEntity.ok(
                resultatService.consulterResultats(enfantId)
        );
    }

    // Consulter les résultats avec les scores par catégorie
    @GetMapping("/enfant/{enfantId}/details")
    public ResponseEntity<List<ResultatDetailDTO>> consulterResultatsAvecDetails(
            @PathVariable Long enfantId) {

        return ResponseEntity.ok(
                resultatService.consulterResultatsAvecDetails(enfantId)
        );
    }

    // Consulter le plan personnalisé
    @GetMapping("/{resultatId}/plan")
    public ResponseEntity<PlanPersonnalise> consulterPlan(
            @PathVariable Long resultatId) {

        return ResponseEntity.ok(
                resultatService.consulterPlan(resultatId)
        );
    }
}
