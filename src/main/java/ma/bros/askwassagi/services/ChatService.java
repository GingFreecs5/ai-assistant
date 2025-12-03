package ma.bros.askwassagi.services;

import ma.bros.askwassagi.dtos.ChatResponseDto;
import ma.bros.askwassagi.entities.Chunk;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final RagSearchService ragSearchService;
    private final ChatClient chatClient; // from Spring AI

    public ChatService(RagSearchService ragSearchService, ChatClient chatClient) {
        this.ragSearchService = ragSearchService;
        this.chatClient = chatClient;
    }

    public ChatResponseDto ask(Long orgId, String question) {
        if (orgId == null) {
            throw new IllegalArgumentException("Organization id is required for scoped search");
        }
        List<Chunk> chunks = ragSearchService.findRelevantChunks(question, orgId, 5);

        String context = chunks.stream()
                .map(Chunk::getContent)
                .limit(5)
                .reduce((a, b) -> a + "\n\n---\n\n" + b)
                .orElse("");

        String prompt = """
                You are an AI assistant for a training company.
                Use ONLY the following context to answer the user's question.
                If the answer is not in the context, say you don't know.

                CONTEXT:
                %s

                QUESTION:
                %s
                """.formatted(context, question);

        var response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return new ChatResponseDto(question, response);
    }
}
