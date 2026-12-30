package fr.uga.gestioncinema.service.impl;

import fr.uga.gestioncinema.service.AssistantIaService;
import fr.uga.gestioncinema.service.AssistantIaShowtimeService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * The question goes to the model. For showtimes, the model asks
 * AssistantIaShowtimeService, cinema-api reads Postgres, then the model writes the answer.
 */
@Service
@RequiredArgsConstructor
public class AssistantIaServiceImpl implements AssistantIaService {

    private static final Logger log = LoggerFactory.getLogger(AssistantIaServiceImpl.class);

    private final ChatClient.Builder chatClientBuilder;
    private final AssistantIaShowtimeService assistantIaShowtimeService;

    @Override
    public String ask(String question) {
        log.info("Assistant question received, length={}", question.length());
        String today = LocalDate.now().toString();
        String answer = chatClientBuilder.build().prompt()
                .system("Tu réponds en français. Aujourd'hui nous sommes le " + today + ". "
                        + "Pour une question sur les films, les horaires ou les salles d'un jour, "
                        + "appelle getShowtimesForDate avec la date au format AAAA-MM-JJ. "
                        + "N'invente aucun horaire. Réponds uniquement avec les séances renvoyées par ce tool.")
                .user(question)
                .tools(assistantIaShowtimeService)
                .call()
                .content();
        log.info("Assistant answer received, length={}", answer == null ? 0 : answer.length());
        return answer;
    }
}
