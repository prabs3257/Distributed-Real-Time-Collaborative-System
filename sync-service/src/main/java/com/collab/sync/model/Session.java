package com.collab.sync.model;

import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;
import org.springframework.data.cassandra.core.mapping.Column;
import lombok.Data;
import java.time.Instant;

@Table("sessions")
@Data
public class Session {
    @PrimaryKey
    private SessionKey key;

    @Column("user_id")
    private String userId;

    @Column("connected_at")
    private Instant connectedAt;

    @Column("last_heartbeat")
    private Instant lastHeartbeat;
}
