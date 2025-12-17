package com.collab.sync.model;

import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyClass;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import lombok.Data;
import java.io.Serializable;
import java.util.UUID;

@PrimaryKeyClass
@Data
public class SessionKey implements Serializable {
    @PrimaryKeyColumn(name = "doc_id", type = PrimaryKeyType.PARTITIONED)
    private UUID docId;

    @PrimaryKeyColumn(name = "session_id", type = PrimaryKeyType.CLUSTERED)
    private UUID sessionId;
}
