package com.collab.editing.controller;

import com.collab.editing.model.YjsUpdate;
import com.collab.editing.repository.YjsUpdateRepository;
import com.collab.editing.service.CrdtDocumentManager;
import com.collab.editing.service.EditSessionService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.UUID;

@Controller
public class EditingWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final CrdtDocumentManager crdtDocumentManager;
    private final YjsUpdateRepository updateRepository;
    private final EditSessionService sessionService;

    private final java.util.Map<String, UUID> sessionToDocMap = new java.util.concurrent.ConcurrentHashMap<>();

    public EditingWebSocketController(SimpMessagingTemplate messagingTemplate,
            CrdtDocumentManager crdtDocumentManager,
            YjsUpdateRepository updateRepository,
            EditSessionService sessionService) {
        this.messagingTemplate = messagingTemplate;
        this.crdtDocumentManager = crdtDocumentManager;
        this.updateRepository = updateRepository;
        this.sessionService = sessionService;
    }

    @MessageMapping("/document/{docId}/join")
    public void joinDocument(@DestinationVariable UUID docId, SimpMessageHeaderAccessor headerAccessor) {
        String sessionId = headerAccessor.getSessionId();
        String userId = "user-" + sessionId;
        sessionToDocMap.put(sessionId, docId);

        sessionService.createSession(docId, sessionId, userId);

        String senderId = headerAccessor.getFirstNativeHeader("sender-id");
        String lastSyncedSeqStr = headerAccessor.getFirstNativeHeader("last-synced-seq");
        long lastSyncedSeq = 0;
        if (lastSyncedSeqStr != null) {
            try {
                lastSyncedSeq = Long.parseLong(lastSyncedSeqStr);
            } catch (NumberFormatException e) {
            }
        }

        Long maxSeq = updateRepository.findMaxUpdateSeqByDocId(docId);
        if (maxSeq == null)
            maxSeq = 0L;

        java.util.List<YjsUpdate> history;
        if (lastSyncedSeq < maxSeq) {
            history = updateRepository.findByDocIdAndUpdateSeqBetween(docId, lastSyncedSeq, maxSeq);
        } else {
            history = java.util.Collections.emptyList();
        }

        for (YjsUpdate update : history) {
            java.util.Map<String, Object> headers = new java.util.HashMap<>();
            if (senderId != null) {
                headers.put("target-sender-id", senderId);
            }
            messagingTemplate.convertAndSend("/topic/document/" + docId, update.getYjsBinary().array(), headers);
        }
    }

    @MessageMapping("/document/{docId}/update")
    public void handleUpdate(@DestinationVariable UUID docId, @Payload byte[] update,
            SimpMessageHeaderAccessor headerAccessor) {
        crdtDocumentManager.applyUpdate(docId, update);
        Long maxSeq = updateRepository.findMaxUpdateSeqByDocId(docId);
        long nextSeq = (maxSeq != null) ? maxSeq + 1 : 1;

        YjsUpdate yjsUpdate = new YjsUpdate();
        yjsUpdate.setDocId(docId);
        yjsUpdate.setUpdateSeq(nextSeq);
        yjsUpdate.setYjsBinary(ByteBuffer.wrap(update));
        yjsUpdate.setUserId("user-" + headerAccessor.getSessionId());
        yjsUpdate.setTimestamp(Instant.now());

        updateRepository.save(yjsUpdate);

        String senderId = headerAccessor.getFirstNativeHeader("sender-id");
        java.util.Map<String, Object> headers = new java.util.HashMap<>();
        if (senderId != null) {
            headers.put("sender-id", senderId);
        }
        messagingTemplate.convertAndSend("/topic/document/" + docId, update, headers);
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();

        System.out.println("WebSocket disconnected: " + sessionId);

        UUID docId = sessionToDocMap.remove(sessionId);

        if (docId != null) {
            System.out.println("Removing session " + sessionId + " from document " + docId);
            sessionService.removeSession(docId, sessionId);
        }
    }
}
