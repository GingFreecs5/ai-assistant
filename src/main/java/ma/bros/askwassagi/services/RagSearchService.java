package ma.bros.askwassagi.services;

import ma.bros.askwassagi.entities.Chunk;
import ma.bros.askwassagi.repositories.ChunkRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class RagSearchService {

    private final EmbeddingService embeddingService;
    private final ChunkRepository chunkRepository;

    public RagSearchService(EmbeddingService embeddingService,
                            ChunkRepository chunkRepository) {
        this.embeddingService = embeddingService;
        this.chunkRepository = chunkRepository;
    }

    public List<Chunk> findRelevantChunks(String question, Long orgId, int k) {
        float[] embedding = embeddingService.embed(question);
        String vectorLiteral = toVectorLiteral(embedding);
        return chunkRepository.findTopKSimilar(vectorLiteral, orgId, k);
    }

    private String toVectorLiteral(float[] embedding) {
        // pgvector accepts '[0.1,0.2,0.3]' style
        String values = IntStream.range(0, embedding.length)
                .mapToObj(i -> Float.toString(embedding[i]))
                .collect(Collectors.joining(","));
        return "[" + values + "]";
    }
}
