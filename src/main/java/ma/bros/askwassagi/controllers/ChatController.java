package ma.bros.askwassagi.controllers;

import lombok.RequiredArgsConstructor;
import ma.bros.askwassagi.dtos.ChatRequestDto;
import ma.bros.askwassagi.dtos.ChatResponseDto;
import ma.bros.askwassagi.services.ChatService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/api/chat")
    public ChatResponseDto askQuestion(@RequestBody ChatRequestDto request) {
        String question = request.getQuestion();
        Long orgId = request.getOrgId();
        return chatService.ask(orgId, question);
    }
}
