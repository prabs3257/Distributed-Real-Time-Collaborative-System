package com.collab.sync.consumer;

import com.collab.sync.model.SessionEndEvent;
import com.collab.sync.service.DocumentSyncService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class SessionEventConsumer {

    private final DocumentSyncService syncService;
    private final ObjectMapper objectMapper;

    public SessionEventConsumer(DocumentSyncService syncService, ObjectMapper objectMapper) {
        this.syncService = syncService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "session-events", groupId = "sync-workers")
    public void listen(ConsumerRecord<String, Object> record) {
        System.out.println("Kafka message received: " + record.key());
        try {
            Object value = record.value();
            String docIdStr = null;

            if (value instanceof Map) {
                docIdStr = (String) ((Map<?, ?>) value).get("docId");
            } else if (value instanceof String) {
                Map map = objectMapper.readValue((String) value, Map.class);
                docIdStr = (String) map.get("docId");
            }

            if (docIdStr != null) {
                System.out.println("Processing sync for docId: " + docIdStr);
                syncService.syncDocument(UUID.fromString(docIdStr));
                System.out.println("Sync completed for docId: " + docIdStr);
            }
        } catch (Exception e) {
            System.err.println("Error processing Kafka message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
