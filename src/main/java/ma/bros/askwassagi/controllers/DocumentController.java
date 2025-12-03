package ma.bros.askwassagi.controllers;

import ma.bros.askwassagi.entities.Document;
import ma.bros.askwassagi.services.DocumentIngestionService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentIngestionService ingestionService;
    public DocumentController(DocumentIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping(path = "/{orgId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Document> uploadMultipart(@RequestParam("file") MultipartFile file,
                                                    @PathVariable Long orgId) throws Exception {
        Document doc = ingestionService.ingest(file, orgId);
        return ResponseEntity.ok(doc);
    }

    /**
     * Convenience endpoint if the client sends the PDF directly (Content-Type: application/pdf)
     * instead of multipart/form-data. It wraps the bytes into a MultipartFile so we can reuse
     * the same ingestion flow.
     */
    @PostMapping(path = "/{orgId}", consumes = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<Document> uploadRawPdf(@RequestBody byte[] pdfBytes,
                                                 @PathVariable Long orgId) throws Exception {
        MultipartFile file = new InMemoryMultipartFile("file", "document.pdf",
                MediaType.APPLICATION_PDF_VALUE, pdfBytes);
        Document doc = ingestionService.ingest(file, orgId);
        return ResponseEntity.ok(doc);
    }

    /**
     * Minimal MultipartFile implementation backed by a byte array to support raw PDF uploads.
     */
    private record InMemoryMultipartFile(String name, String originalFilename, String contentType,
                                         byte[] content) implements MultipartFile {
        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return content.length == 0;
        }

        @Override
        public long getSize() {
            return content.length;
        }

        @Override
        public byte[] getBytes() {
            return content;
        }

        @Override
        public java.io.InputStream getInputStream() {
            return new java.io.ByteArrayInputStream(content);
        }

        @Override
        public void transferTo(java.io.File dest) throws java.io.IOException, java.lang.IllegalStateException {
            try (var out = new java.io.FileOutputStream(dest)) {
                out.write(content);
            }
        }
    }
}
