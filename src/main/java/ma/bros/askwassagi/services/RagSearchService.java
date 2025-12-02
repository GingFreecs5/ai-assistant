package ma.bros.askwassagi.services;

import ma.bros.askwassagi.entities.Chunk;
import ma.bros.askwassagi.repositories.ChunkRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagSearchService {

    private final EmbeddingService embeddingService;
    private final ChunkRepository chunkRepository;

    public RagSearchService(EmbeddingService embeddingService,
                            ChunkRepository chunkRepository) {
        this.embeddingService = embeddingService;
        this.chunkRepository = chunkRepository;
    }

    public List<Chunk> findRelevantChunks(String question, int k) {
        float[] questionEmbedding = embeddingService.embed(question);
        return chunkRepository.findTopKSimilar(questionEmbedding, k);
    }
}