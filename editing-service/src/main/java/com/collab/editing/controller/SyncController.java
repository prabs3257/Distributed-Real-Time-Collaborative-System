package com.collab.editing.controller;

import com.collab.editing.dto.SyncResponse;
import com.collab.editing.service.UpdateSyncService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/sync")
public class SyncController {

    private final UpdateSyncService updateSyncService;

    public SyncController(UpdateSyncService updateSyncService) {
        this.updateSyncService = updateSyncService;
    }

    @GetMapping("/{docId}")
    public ResponseEntity<SyncResponse> syncUpdates(@PathVariable UUID docId, @RequestParam long fromSeq) {
        return ResponseEntity.ok(updateSyncService.getSyncUpdates(docId, fromSeq));
    }
}
