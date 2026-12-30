package fr.uga.gestioncinema.web;

import fr.uga.gestioncinema.dto.AssistantAskRequest;
import fr.uga.gestioncinema.dto.AssistantAskResponse;
import fr.uga.gestioncinema.service.AssistantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AssistantController {

    private final AssistantService assistantService;

    @PostMapping("/assistant/ask")
    public ResponseEntity<AssistantAskResponse> ask(@RequestBody AssistantAskRequest request) {
        String answer = assistantService.ask(request.question());
        return ResponseEntity.ok(new AssistantAskResponse(answer));
    }
}
