package dev.felipecordeiro.docmind.document;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "documents")
public class DocumentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String contentType;

    @Column(nullable = false)
    private long fileSize;

    @Column(nullable = false)
    private int chunkCount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime uploadedAt;

    protected DocumentEntity() {
    }

    public DocumentEntity(String fileName, String contentType, long fileSize, int chunkCount) {
        this.fileName = fileName;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.chunkCount = chunkCount;
    }

    @PrePersist
    protected void onCreate() {
        this.uploadedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public long getFileSize() {
        return fileSize;
    }

    public int getChunkCount() {
        return chunkCount;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}
