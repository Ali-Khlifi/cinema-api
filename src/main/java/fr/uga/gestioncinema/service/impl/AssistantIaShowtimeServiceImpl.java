package fr.uga.gestioncinema.service.impl;

import fr.uga.gestioncinema.dto.AssistantIaShowtimeDto;
import fr.uga.gestioncinema.dto.FilmProjectionDto;
import fr.uga.gestioncinema.service.AssistantIaShowtimeService;
import fr.uga.gestioncinema.service.FilmProjectionService;
import fr.uga.gestioncinema.service.FilmService;
import fr.uga.gestioncinema.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Java tool for step 3. The model sees only the name, the description,
 * and the date parameter. cinema-api executes this method and reads Postgres.
 */
@Service
@RequiredArgsConstructor
public class AssistantIaShowtimeServiceImpl implements AssistantIaShowtimeService {

    private static final Logger log = LoggerFactory.getLogger(AssistantIaShowtimeServiceImpl.class);

    private final FilmProjectionService filmProjectionService;
    private final FilmService filmService;
    private final RoomService roomService;

    @Override
    @Tool(description = "Liste les séances de cinéma pour une date. À utiliser quand la question porte sur les films, les horaires ou les salles d'un jour.")
    public List<AssistantIaShowtimeDto> getShowtimesForDate(
            @ToolParam(description = "Date au format AAAA-MM-JJ, par exemple 2026-12-30") String date) {

        LocalDate projectionDate = LocalDate.parse(date);
        List<AssistantIaShowtimeDto> showtimes = filmProjectionService.findByDate(projectionDate)
                .stream()
                .sorted(Comparator.comparing(FilmProjectionDto::getStartTime))
                .map(this::toShowtime)
                .toList();

        log.info("Showtime tool date={}, count={}", projectionDate, showtimes.size());
        return showtimes;
    }

    private AssistantIaShowtimeDto toShowtime(FilmProjectionDto projection) {
        String filmTitle = projection.getFilm() != null && projection.getFilm().getTitle() != null
                ? projection.getFilm().getTitle()
                : filmService.fetchOne(projection.getFilmId()).getTitle();
        String roomName = roomService.fetchOne(projection.getRoomId()).getName();

        return AssistantIaShowtimeDto.builder()
                .filmTitle(filmTitle)
                .date(projection.getProjectionDate().toString())
                .startTime(projection.getStartTime().toString())
                .endTime(projection.getEndTime().toString())
                .roomName(roomName)
                .build();
    }
}
