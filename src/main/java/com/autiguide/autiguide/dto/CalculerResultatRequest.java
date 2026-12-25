package com.autiguide.autiguide.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculerResultatRequest {

    private Long enfantId;

    private Long questionnaireId;

    private Integer age;

    private List<ReponseRequestDTO> reponses;
}