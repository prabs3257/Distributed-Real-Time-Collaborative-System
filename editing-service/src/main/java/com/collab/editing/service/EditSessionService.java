package com.collab.editing.service;

import com.collab.editing.model.Session;
import com.collab.editing.repository.SessionRepository;
import com.collab.editing.repository.YjsUpdateRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class EditSessionService {

    private final SessionRepository sessionRepository;
    private final YjsUpdateRepository updateRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final CrdtDocumentManager crdtDocumentManager;
    private final com.collab.editing.client.SyncServiceClient syncServiceClient;

    public EditSessionService(SessionRepository sessionRepository,
            YjsUpdateRepository updateRepository,
            KafkaTemplate<String, Object> kafkaTemplate,
            CrdtDocumentManager crdtDocumentManager,
            com.collab.editing.client.SyncServiceClient syncServiceClient) {
        this.sessionRepository = sessionRepository;
        this.updateRepository = updateRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.crdtDocumentManager = crdtDocumentManager;
        this.syncServiceClient = syncServiceClient;
    }

    public void createSession(UUID docId, String sessionId, String userId) {
        Session session = new Session();
        session.setDocId(docId);
        session.setSessionId(UUID.fromString(sessionId));
        session.setUserId(userId);
        session.setConnectedAt(Instant.now());
        session.setLastHeartbeat(Instant.now());
        sessionRepository.save(session);
    }

    public void removeSession(UUID docId, String sessionId) {
        System.out.println("removeSession called for docId: " + docId + ", sessionId: " + sessionId);

        try {
            sessionRepository.deleteByDocIdAndSessionId(docId, UUID.fromString(sessionId));
            System.out.println("Session deleted from Cassandra");
        } catch (Exception e) {
            System.err.println("Error deleting session: " + e.getMessage());
            e.printStackTrace();
        }

        long count = sessionRepository.countByDocId(docId);
        System.out.println("Remaining sessions for docId " + docId + ": " + count);

        if (count == 0) {
            System.out.println("Last session disconnected! Triggering direct sync...");
            syncServiceClient.triggerSync(docId);
            crdtDocumentManager.removeDocument(docId);
        }
    }

    public void publishSessionEndEvent(UUID docId) {
        Long maxSeq = updateRepository.findMaxUpdateSeqByDocId(docId);
        long lastSeq = (maxSeq != null) ? maxSeq : 0;

        Map<String, Object> event = new HashMap<>();
        event.put("docId", docId.toString());
        event.put("lastEditSeq", lastSeq);
        event.put("timestamp", Instant.now().toString());

        System.out.println("Publishing Kafka event for docId: " + docId + ", lastSeq: " + lastSeq);
        kafkaTemplate.send("session-events", docId.toString(), event);
        System.out.println("Kafka event published successfully");
    }

    @Scheduled(fixedRate = 60000)
    public void cleanupStaleSessions() {
        // Logic to remove sessions with old heartbeats
    }
}
