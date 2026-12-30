package fr.uga.gestioncinema.web;

import fr.uga.gestioncinema.dto.AssistantIaAskDto;
import fr.uga.gestioncinema.mappers.AssistantIaMapper;
import fr.uga.gestioncinema.service.AssistantIaService;
import lombok.RequiredArgsConstructor;
import org.openapitools.api.AssistantIaApi;
import org.openapitools.model.AssistantIaAnswerOpenApiModel;
import org.openapitools.model.AssistantIaAskOpenApiModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for the cinema assistant.
 * Implements the AssistantIaApi interface generated from OpenAPI specification.
 */
@RestController
@RequiredArgsConstructor
@CrossOrigin("*")
public class AssistantIaController implements AssistantIaApi {

    private final AssistantIaService service;
    private final AssistantIaMapper mapper;

    @Override
    public ResponseEntity<AssistantIaAnswerOpenApiModel> ask(AssistantIaAskOpenApiModel model) {
        AssistantIaAskDto dto = mapper.toDto(model);
        dto.setAnswer(service.ask(dto.getQuestion()));
        return ResponseEntity.ok(mapper.toOpenApiModel(dto));
    }
}
