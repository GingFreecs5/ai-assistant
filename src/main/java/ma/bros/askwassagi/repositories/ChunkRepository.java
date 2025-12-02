package ma.bros.askwassagi.repositories;

import ma.bros.askwassagi.entities.Chunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChunkRepository extends JpaRepository<Chunk, Long> {

    @Query(value = """
            SELECT *
            FROM chunks
            ORDER BY embedding <-> :embedding
            LIMIT :k
            """,
            nativeQuery = true)
    List<Chunk> findTopKSimilar(@Param("embedding") float[] embedding,
                                @Param("k") int k);
}