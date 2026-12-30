package fr.uga.gestioncinema.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One showtime returned to the model. No poster bytes, no reservation data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssistantIaShowtimeDto {
    private String filmTitle;
    private String date;
    private String startTime;
    private String endTime;
    private String roomName;
}
