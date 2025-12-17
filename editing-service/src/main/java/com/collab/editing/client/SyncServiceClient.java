package com.collab.editing.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Component
public class SyncServiceClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String SYNC_SERVICE_URL = "http://localhost:8083";

    public void triggerSync(UUID docId) {
        try {
            System.out.println("Triggering direct sync for docId: " + docId);
            restTemplate.postForEntity(
                    SYNC_SERVICE_URL + "/api/sync/" + docId,
                    null,
                    String.class);
            System.out.println("Sync triggered successfully for docId: " + docId);
        } catch (Exception e) {
            System.err.println("Failed to trigger sync: " + e.getMessage());
        }
    }
}
