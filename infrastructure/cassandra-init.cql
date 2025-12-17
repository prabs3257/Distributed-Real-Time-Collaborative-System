CREATE KEYSPACE IF NOT EXISTS collab 
WITH replication = {'class': 'NetworkTopologyStrategy', 'datacenter1': 1};

-- Document metadata
CREATE TABLE IF NOT EXISTS collab.documents (
    doc_id UUID PRIMARY KEY,
    version INT,
    s3_key TEXT,
    title TEXT,
    owner_id TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    update_count BIGINT,
    s3_synced_seq BIGINT
);

-- CRDT updates (time-series with TTL)
CREATE TABLE IF NOT EXISTS collab.yjs_updates (
    doc_id UUID,
    update_seq BIGINT,
    yjs_binary BLOB,
    user_id TEXT,
    timestamp TIMESTAMP,
    PRIMARY KEY (doc_id, update_seq)
) WITH CLUSTERING ORDER BY (update_seq ASC)
  AND default_time_to_live = 604800;  -- 7 days TTL

-- Active sessions
CREATE TABLE IF NOT EXISTS collab.sessions (
    doc_id UUID,
    session_id UUID,
    user_id TEXT,
    connected_at TIMESTAMP,
    last_heartbeat TIMESTAMP,
    PRIMARY KEY (doc_id, session_id)
);

-- Secondary index for session counting
CREATE INDEX IF NOT EXISTS sessions_doc_idx ON collab.sessions (doc_id);
