package com.collab.editing.repository;

import com.collab.editing.model.Session;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SessionRepository extends CassandraRepository<Session, UUID> {

    @Query("SELECT COUNT(*) FROM sessions WHERE doc_id = ?0")
    long countByDocId(UUID docId);

    @Query("DELETE FROM sessions WHERE doc_id = ?0 AND session_id = ?1")
    void deleteByDocIdAndSessionId(UUID docId, UUID sessionId);
}
