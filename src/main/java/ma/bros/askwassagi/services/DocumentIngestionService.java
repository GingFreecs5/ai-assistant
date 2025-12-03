package ma.bros.askwassagi.services;

import ma.bros.askwassagi.entities.Chunk;
import ma.bros.askwassagi.entities.Document;
import ma.bros.askwassagi.entities.Organization;
import ma.bros.askwassagi.exceptions.ValueNotFoundException;
import ma.bros.askwassagi.repositories.ChunkRepository;
import ma.bros.askwassagi.repositories.DocumentRepository;
import ma.bros.askwassagi.repositories.OrganizationRepository;
import ma.bros.askwassagi.utils.TextChunker;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentIngestionService {

    private final DocumentRepository documentRepository;
    private final ChunkRepository chunkRepository;
    private final EmbeddingService embeddingService;
    private final Tika tika = new Tika();
    private final OrganizationRepository organizationRepository;

    public DocumentIngestionService(
            DocumentRepository documentRepository,
            ChunkRepository chunkRepository,
            EmbeddingService embeddingService,
            OrganizationRepository organizationRepository) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.embeddingService = embeddingService;
        this.organizationRepository = organizationRepository;
    }

    @Transactional
    public Document ingest(MultipartFile file, Long orgId) throws IOException, TikaException {
        String originalFilename = file.getOriginalFilename();
        String title = originalFilename != null ? originalFilename : "Document";
        String mimeType = file.getContentType();

        // 1) create Document entity
        Document doc = new Document();
        doc.setTitle(title);
        doc.setFilename(title);
        doc.setType(mimeType);
        doc.setUploadedAt(Instant.now());

        Organization org=organizationRepository.findById(orgId)
                .orElseThrow(()->new ValueNotFoundException("Organization Not Found with Id : "+orgId));
        doc.setOrganization(org);

        doc = documentRepository.save(doc);

        // 2) extract text with Tika
        String text = tika.parseToString(file.getInputStream());

        // 3) chunk the text
        List<String> chunksText = TextChunker.splitByLength(text, 1500);

        // 4) embed each chunk + create Chunk entities
        List<Chunk> chunks = new ArrayList<>();
        int index = 0;
        for (String chunkText : chunksText) {
            float[] embedding = embeddingService.embed(chunkText);

            Chunk chunk = new Chunk();
            chunk.setDocument(doc);
            chunk.setContent(chunkText);
            chunk.setChunkIndex(index++);
            chunk.setPageReference(null); // we can improve later with page-level info
            chunk.setEmbedding(embedding);

            chunks.add(chunk);
        }

        chunkRepository.saveAll(chunks);

        // attach to doc if you have bi-directional mapping
        doc.setChunks(chunks);

        return doc;
    }

    @Transactional
    public Document ingestRawText(String title, String content, Long orgId) {
        Document doc = new Document();
        doc.setTitle(title);
        doc.setFilename(title + ".txt");
        doc.setType("text/plain");
        doc.setUploadedAt(Instant.now());
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ValueNotFoundException("Organization Not Found with Id : " + orgId));
        doc.setOrganization(org);
        doc = documentRepository.save(doc);

        List<String> chunksText = TextChunker.splitByLength(content, 1500);

        List<Chunk> chunks = new ArrayList<>();
        int index = 0;
        for (String chunkText : chunksText) {
            float[] embedding = embeddingService.embed(chunkText);
            Chunk chunk = new Chunk();
            chunk.setDocument(doc);
            chunk.setContent(chunkText);
            chunk.setChunkIndex(index++);
            chunk.setPageReference(null);
            chunk.setEmbedding(embedding);
            chunks.add(chunk);
        }

        chunkRepository.saveAll(chunks);
        doc.setChunks(chunks);
        return doc;
    }
}
