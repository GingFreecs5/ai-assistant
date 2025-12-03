package ma.bros.askwassagi.repositories;

import ma.bros.askwassagi.entities.Chunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChunkRepository extends JpaRepository<Chunk, Long> {
    @Query(value = """
            SELECT c.*
            FROM chunks c
            JOIN documents d ON c.document_id = d.id
            WHERE d.organization_id = :orgId
            ORDER BY c.embedding <-> CAST(:embedding AS vector)
            LIMIT :k
            """,
            nativeQuery = true)
    List<Chunk> findTopKSimilar(@Param("embedding") String embeddingLiteral,
                                @Param("orgId") Long orgId,
                                @Param("k") int k);
}
