package com.collab.editing.model;

import lombok.Data;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.UUID;

@Data
@Table("yjs_updates")
public class YjsUpdate {

    @PrimaryKeyColumn(name = "doc_id", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
    private UUID docId;

    @PrimaryKeyColumn(name = "update_seq", ordinal = 1, type = PrimaryKeyType.CLUSTERED)
    private long updateSeq;

    @Column("yjs_binary")
    private ByteBuffer yjsBinary;

    @Column("user_id")
    private String userId;

    private Instant timestamp;
}
