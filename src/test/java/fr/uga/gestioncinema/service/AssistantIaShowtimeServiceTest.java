package fr.uga.gestioncinema.service;

import fr.uga.gestioncinema.dto.AssistantIaShowtimeDto;
import fr.uga.gestioncinema.dto.FilmDto;
import fr.uga.gestioncinema.dto.FilmProjectionDto;
import fr.uga.gestioncinema.dto.RoomDto;
import fr.uga.gestioncinema.service.impl.AssistantIaShowtimeServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AssistantIaShowtimeServiceImpl}. No model call, no database.
 */
@ExtendWith(MockitoExtension.class)
class AssistantIaShowtimeServiceTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 30);

    @Mock
    private FilmProjectionService filmProjectionService;

    @Mock
    private FilmService filmService;

    @Mock
    private RoomService roomService;

    @InjectMocks
    private AssistantIaShowtimeServiceImpl assistantIaShowtimeService;

    @Test
    @DisplayName("getShowtimesForDate returns title, date, times and room, ordered by start time")
    void getShowtimesForDate_returnsShowtimesOrderedByStartTime() {
        FilmProjectionDto later = FilmProjectionDto.builder()
                .filmId(5L)
                .roomId(2L)
                .projectionDate(DATE)
                .startTime(LocalTime.of(20, 30))
                .endTime(LocalTime.of(22, 40))
                .film(FilmDto.builder().id(5L).title("Film du soir").build())
                .build();
        FilmProjectionDto earlier = FilmProjectionDto.builder()
                .filmId(6L)
                .roomId(1L)
                .projectionDate(DATE)
                .startTime(LocalTime.of(14, 0))
                .endTime(LocalTime.of(16, 10))
                .build();

        when(filmProjectionService.findByDate(DATE)).thenReturn(List.of(later, earlier));
        when(roomService.fetchOne(1L)).thenReturn(RoomDto.builder().id(1L).name("Salle 1").build());
        when(roomService.fetchOne(2L)).thenReturn(RoomDto.builder().id(2L).name("Salle 2").build());
        when(filmService.fetchOne(6L)).thenReturn(FilmDto.builder().id(6L).title("Film de l'après-midi").build());

        List<AssistantIaShowtimeDto> result = assistantIaShowtimeService.getShowtimesForDate("2026-12-30");

        assertThat(result).containsExactly(
                AssistantIaShowtimeDto.builder()
                        .filmTitle("Film de l'après-midi")
                        .date("2026-12-30")
                        .startTime("14:00")
                        .endTime("16:10")
                        .roomName("Salle 1")
                        .build(),
                AssistantIaShowtimeDto.builder()
                        .filmTitle("Film du soir")
                        .date("2026-12-30")
                        .startTime("20:30")
                        .endTime("22:40")
                        .roomName("Salle 2")
                        .build()
        );
        verify(filmProjectionService).findByDate(DATE);
        verify(filmService).fetchOne(6L);
    }
}
