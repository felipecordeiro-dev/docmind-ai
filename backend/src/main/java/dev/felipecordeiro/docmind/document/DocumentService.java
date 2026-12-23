package dev.felipecordeiro.docmind.document;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final VectorStore vectorStore;

    public DocumentService(DocumentRepository documentRepository, VectorStore vectorStore) {
        this.documentRepository = documentRepository;
        this.vectorStore = vectorStore;
    }

    @Transactional
    public DocumentResponse upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("O arquivo enviado está vazio.");
        }

        // 1. Extrai o texto do documento (PDF, DOCX, TXT, etc.) usando Apache Tika
        TikaDocumentReader reader = new TikaDocumentReader(file.getResource());
        List<Document> rawDocuments = reader.get();

        // 2. Divide o texto em pedaços menores (chunks) para caber nos embeddings e na busca
        TokenTextSplitter splitter = TokenTextSplitter.builder().build();
        List<Document> chunks = splitter.apply(rawDocuments);

        if (chunks.isEmpty()) {
            throw new IllegalArgumentException("Não foi possível extrair texto legível deste arquivo.");
        }

        String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "documento";
        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

        // 3. Salva os metadados no PostgreSQL para gerar o ID único do documento
        DocumentEntity savedEntity = documentRepository.save(
                new DocumentEntity(fileName, contentType, file.getSize(), chunks.size())
        );

        // 4. Anexa metadados em cada chunk para rastrear a fonte nas respostas da IA e permitir exclusão
        String documentId = savedEntity.getId().toString();
        for (int i = 0; i < chunks.size(); i++) {
            Document chunk = chunks.get(i);
            chunk.getMetadata().put("document_id", documentId);
            chunk.getMetadata().put("file_name", fileName);
            chunk.getMetadata().put("chunk_index", i);
        }

        // 5. Gera os embeddings no Gemini e salva os vetores no PostgreSQL (pgvector)
        vectorStore.add(chunks);

        return DocumentResponse.from(savedEntity);
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> listAll() {
        return documentRepository.findAllByOrderByUploadedAtDesc()
                .stream()
                .map(DocumentResponse::from)
                .toList();
    }

    @Transactional
    public void delete(UUID id) {
        if (!documentRepository.existsById(id)) {
            throw new IllegalArgumentException("Documento não encontrado: " + id);
        }

        // Remove primeiro os vetores associados a este documento no pgvector
        var filter = new FilterExpressionBuilder()
                .eq("document_id", id.toString())
                .build();
        vectorStore.delete(filter);

        // Depois remove o registro de metadados na tabela documents
        documentRepository.deleteById(id);
    }
}
