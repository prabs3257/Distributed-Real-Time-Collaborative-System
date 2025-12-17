package com.collab.document.controller;

import com.collab.document.model.Document;
import com.collab.document.service.DocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    public ResponseEntity<Document> createDocument(@RequestBody Map<String, String> payload) {
        String title = payload.get("title");
        String ownerId = payload.get("ownerId");
        Document doc = documentService.createDocument(title, ownerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(doc);
    }

    @GetMapping("/{docId}")
    public ResponseEntity<Document> getDocument(@PathVariable UUID docId) {
        return ResponseEntity.ok(documentService.getDocumentMetadata(docId));
    }

    @GetMapping("/{docId}/url")
    public ResponseEntity<Map<String, String>> getDocumentUrl(@PathVariable UUID docId) {
        String url = documentService.getDocumentUrl(docId);
        return ResponseEntity.ok(Map.of("url", url));
    }
}
