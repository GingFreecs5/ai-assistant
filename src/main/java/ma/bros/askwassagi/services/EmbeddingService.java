package ma.bros.askwassagi.services;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public float[] embed(String text) {
        // Single text -> one vector
        return embeddingModel.embed(text);
    }

    public List<float[]> embedAll(List<String> texts) {
        // Batch texts -> list of vectors
        return embeddingModel.embed(texts);
    }
}
