package com.autiguide.autiguide.dto;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultatDetailDTO {

    private Long id;

    private Long enfantId;

    private int score;

    private String niveauRisque;

    private LocalDate dateEvaluation;

    private Integer communicationLevel;

    private Integer socialScore;

    private Integer comportementScore;
}