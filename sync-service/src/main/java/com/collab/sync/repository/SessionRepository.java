package com.collab.sync.repository;

import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.UUID;

import com.collab.sync.model.Session;
import com.collab.sync.model.SessionKey;

// We don't need the full Session entity here, just the count query
@Repository
public interface SessionRepository extends CassandraRepository<Session, SessionKey> {

    @Query("SELECT COUNT(*) FROM sessions WHERE doc_id = ?0")
    long countByDocId(UUID docId);
}
