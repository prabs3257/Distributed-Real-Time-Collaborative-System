package com.collab.sync.model;

import lombok.Data;
import java.time.Instant;
import java.util.UUID;

@Data
public class SessionEndEvent {
    private String docId;
    private long lastEditSeq;
    private String timestamp;
}
