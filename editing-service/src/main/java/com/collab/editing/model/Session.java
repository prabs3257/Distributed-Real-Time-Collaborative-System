package com.collab.editing.model;

import lombok.Data;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Data
@Table("sessions")
public class Session {

    @PrimaryKeyColumn(name = "doc_id", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
    private UUID docId;

    @PrimaryKeyColumn(name = "session_id", ordinal = 1, type = PrimaryKeyType.CLUSTERED)
    private UUID sessionId;

    @Column("user_id")
    private String userId;

    @Column("connected_at")
    private Instant connectedAt;

    @Column("last_heartbeat")
    private Instant lastHeartbeat;
}
