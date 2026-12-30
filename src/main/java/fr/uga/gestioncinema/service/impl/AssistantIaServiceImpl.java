package fr.uga.gestioncinema.service.impl;

import fr.uga.gestioncinema.service.AssistantIaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * First Spring AI call: the question goes to the model, the answer comes back.
 * No cinema service is called here. The model cannot see the database yet.
 */
@Service
public class AssistantIaServiceImpl implements AssistantIaService {

    private static final Logger log = LoggerFactory.getLogger(AssistantIaServiceImpl.class);

    private final ChatClient chatClient;

    public AssistantIaServiceImpl(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public String ask(String question) {
        log.info("Assistant question received, length={}", question.length());
        String answer = chatClient.prompt()
                .system("Tu réponds en français, en une ou deux phrases. Tu n'as pas accès aux séances du cinéma.")
                .user(question)
                .call()
                .content();
        log.info("Assistant answer received, length={}", answer == null ? 0 : answer.length());
        return answer;
    }
}
