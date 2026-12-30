package fr.uga.gestioncinema.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for an assistant question and its answer.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssistantIaAskDto {
    private String question;
    private String answer;
}
