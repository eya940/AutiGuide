package com.autiguide.autiguide.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReponseRequestDTO {

    private Long questionId;

    private Boolean valeur;
}