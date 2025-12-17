package com.collab.editing.service;

import org.springframework.stereotype.Service;

import java.nio.ByteBuffer;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CrdtDocumentManager {

    private final Map<UUID, byte[]> activeDocuments = new ConcurrentHashMap<>();

    public void applyUpdate(UUID docId, byte[] update) {
        activeDocuments.putIfAbsent(docId, new byte[0]);
    }

    public byte[] getCurrentState(UUID docId) {
        return activeDocuments.getOrDefault(docId, new byte[0]);
    }

    public void removeDocument(UUID docId) {
        activeDocuments.remove(docId);
    }
}
