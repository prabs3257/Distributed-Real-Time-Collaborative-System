package com.collab.sync.repository;

import com.collab.sync.model.Document;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DocumentRepository extends CassandraRepository<Document, UUID> {
}
