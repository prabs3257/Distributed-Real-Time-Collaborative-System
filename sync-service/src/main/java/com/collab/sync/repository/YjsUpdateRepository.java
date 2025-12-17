package com.collab.sync.repository;

import com.collab.sync.model.YjsUpdate;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface YjsUpdateRepository extends CassandraRepository<YjsUpdate, YjsUpdate> {

    @Query("SELECT * FROM yjs_updates WHERE doc_id = ?0 AND update_seq > ?1 AND update_seq <= ?2")
    List<YjsUpdate> findByDocIdAndUpdateSeqBetween(UUID docId, long startSeq, long endSeq);

    @Query("SELECT MAX(update_seq) FROM yjs_updates WHERE doc_id = ?0")
    Long findMaxUpdateSeqByDocId(UUID docId);

    @Query("DELETE FROM yjs_updates WHERE doc_id = ?0 AND update_seq <= ?1")
    void deleteByDocIdAndUpdateSeqLessThanEqual(UUID docId, long seq);
}
