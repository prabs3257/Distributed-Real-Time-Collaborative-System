package com.collab.sync.controller;

import com.collab.sync.service.DocumentSyncService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/sync")
public class SyncController {

    private final DocumentSyncService syncService;

    public SyncController(DocumentSyncService syncService) {
        this.syncService = syncService;
    }

    @PostMapping("/{docId}")
    public String triggerSync(@PathVariable UUID docId) {
        System.out.println("Received sync request for docId: " + docId);
        syncService.syncDocument(docId);
        return "Sync triggered for " + docId;
    }
}
