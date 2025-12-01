package ma.bros.askwassagi.services;

import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public float[] embed(String text) {
        // Single text to one embedding vector
        EmbeddingResponse response = embeddingModel.call(new EmbeddingRequest(List.of(text), null));
        return toFloatArray(response.getResults().get(0));
    }

    public List<float[]> embedAll(List<String> texts) {
        EmbeddingResponse response = embeddingModel.call(new EmbeddingRequest(texts, null));
        return response.getResults()
                .stream()
                .map(this::toFloatArray)
                .toList();
    }

    private float[] toFloatArray(Embedding embedding) {
        Object output = embedding.getOutput();
        if (output instanceof float[] floats) {
            return floats;
        }
        if (output instanceof double[] doubles) {
            float[] floats = new float[doubles.length];
            for (int i = 0; i < doubles.length; i++) {
                floats[i] = (float) doubles[i];
            }
            return floats;
        }
        if (output instanceof List<?> list) {
            float[] floats = new float[list.size()];
            for (int i = 0; i < list.size(); i++) {
                floats[i] = ((Number) list.get(i)).floatValue();
            }
            return floats;
        }
        throw new IllegalStateException("Unsupported embedding output type: " + output.getClass());
    }
}
