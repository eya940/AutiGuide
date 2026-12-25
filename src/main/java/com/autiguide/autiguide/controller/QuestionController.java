
package com.autiguide.autiguide.controller;

import com.autiguide.autiguide.entity.Question;
import com.autiguide.autiguide.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/question")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class QuestionController {

    private final QuestionService questionService;

    @PostMapping("/questionnaire/{questionnaireId}")
    public ResponseEntity<Question> creer(
            @PathVariable Long questionnaireId,
            @RequestBody Question question) {

        return ResponseEntity.ok(
                questionService.sauvegarder(questionnaireId, question));
    }

    // Sauvegarder toutes les questions
    @PutMapping("/questionnaire/{questionnaireId}/toutes")
    public ResponseEntity<List<Question>> sauvegarderToutes(
            @PathVariable Long questionnaireId,
            @RequestBody List<Question> questions) {

        return ResponseEntity.ok(
                questionService.sauvegarderToutes(questionnaireId, questions));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Question> trouverParId(@PathVariable Long id) {
        return ResponseEntity.ok(questionService.trouverParId(id));
    }

    @GetMapping("/questionnaire/{questionnaireId}")
    public ResponseEntity<List<Question>> trouverParQuestionnaire(
            @PathVariable Long questionnaireId) {

        return ResponseEntity.ok(
                questionService.trouverParQuestionnaire(questionnaireId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Question> modifier(
            @PathVariable Long id,
            @RequestBody Question question) {

        return ResponseEntity.ok(
                questionService.modifier(id, question));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable Long id) {
        questionService.supprimer(id);
        return ResponseEntity.ok("Question supprimée avec succès");
    }
}
