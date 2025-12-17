package com.collab.document.service;

import com.collab.document.model.Document;
import com.collab.document.repository.DocumentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final S3Service s3Service;

    public DocumentService(DocumentRepository documentRepository, S3Service s3Service) {
        this.documentRepository = documentRepository;
        this.s3Service = s3Service;
    }

    public Document createDocument(String title, String ownerId) {
        UUID docId = UUID.randomUUID();
        int version = 1;
        String s3Key = docId + "-v" + version + ".bin";

        // Create empty Yjs doc (simulated as empty byte array for now)
        // In a real implementation, we'd initialize a YDoc and encode it
        byte[] emptyDoc = new byte[0];

        s3Service.uploadDocument(s3Key, emptyDoc);

        Document doc = new Document();
        doc.setDocId(docId);
        doc.setVersion(version);
        doc.setS3Key(s3Key);
        doc.setTitle(title);
        doc.setOwnerId(ownerId);
        doc.setCreatedAt(Instant.now());
        doc.setUpdatedAt(Instant.now());
        doc.setUpdateCount(0);
        doc.setS3SyncedSeq(0);

        return documentRepository.save(doc);
    }

    public Document getDocumentMetadata(UUID docId) {
        return documentRepository.findById(docId)
                .orElseThrow(() -> new RuntimeException("Document not found"));
    }

    public String getDocumentUrl(UUID docId) {
        Document doc = getDocumentMetadata(docId);
        return s3Service.getDocumentUrl(doc.getS3Key());
    }
}
