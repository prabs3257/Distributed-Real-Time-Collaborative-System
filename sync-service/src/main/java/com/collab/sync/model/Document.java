package com.collab.sync.model;

import lombok.Data;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Data
@Table("documents")
public class Document {

    @PrimaryKey("doc_id")
    private UUID docId;

    private int version;

    @Column("s3_key")
    private String s3Key;

    @Column("update_count")
    private long updateCount;

    @Column("s3_synced_seq")
    private long s3SyncedSeq;
}
