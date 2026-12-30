package fr.uga.gestioncinema.service;

import fr.uga.gestioncinema.dto.AssistantIaShowtimeDto;

import java.util.List;

/**
 * Service interface for showtimes exposed to the assistant.
 */
public interface AssistantIaShowtimeService {

    List<AssistantIaShowtimeDto> getShowtimesForDate(String date);
}
