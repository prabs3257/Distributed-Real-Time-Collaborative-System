package com.collab.sync.service;

import com.collab.sync.model.Document;
import com.collab.sync.model.YjsUpdate;
import com.collab.sync.repository.DocumentRepository;
import com.collab.sync.repository.YjsUpdateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DocumentSyncService {

    private final DocumentRepository documentRepository;
    private final YjsUpdateRepository updateRepository;
    private final S3Client s3Client;
    private final YjsApplicator yjsApplicator;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    public DocumentSyncService(DocumentRepository documentRepository,
            YjsUpdateRepository updateRepository,
            S3Client s3Client,
            YjsApplicator yjsApplicator) {
        this.documentRepository = documentRepository;
        this.updateRepository = updateRepository;
        this.s3Client = s3Client;
        this.yjsApplicator = yjsApplicator;
    }

    public void syncDocument(UUID docId) {
        try {
            System.out.println("=== SYNC START for docId: " + docId + " ===");

            System.out.println("Step 1: Starting sync (session check done by caller)...");

            System.out.println("Step 2: Getting document metadata...");
            Document doc = documentRepository.findById(docId).orElse(null);
            if (doc == null) {
                System.out.println("Document not found: " + docId);
                return;
            }
            System.out.println("Document found, s3Key: " + doc.getS3Key());

            long lastSyncedSeq = doc.getS3SyncedSeq();

            System.out.println("Step 3: Querying max seq from updates...");
            Long maxSeqFromUpdates = updateRepository.findMaxUpdateSeqByDocId(docId);
            long currentUpdateCount = (maxSeqFromUpdates != null) ? maxSeqFromUpdates : 0;

            System.out.println("lastSyncedSeq: " + lastSyncedSeq + ", currentUpdateCount: " + currentUpdateCount);

            if (lastSyncedSeq >= currentUpdateCount) {
                System.out.println("Already synced - no new updates");
                return;
            }

            System.out.println("Step 4: Fetching updates from Cassandra...");
            List<YjsUpdate> updates = updateRepository.findByDocIdAndUpdateSeqBetween(docId, lastSyncedSeq,
                    currentUpdateCount);
            System.out.println("Found " + updates.size() + " updates to sync");
            if (updates.isEmpty()) {
                System.out.println("No updates found, returning");
                return;
            }

            System.out.println("Step 5: Downloading base state from S3: " + doc.getS3Key());
            byte[] baseState = downloadFromS3(doc.getS3Key());
            System.out.println("Downloaded base state from S3, size: " + baseState.length);

            System.out.println("Step 6: Applying " + updates.size() + " updates...");
            List<byte[]> updateBytes = updates.stream()
                    .map(u -> u.getYjsBinary().array())
                    .collect(Collectors.toList());

            byte[] newState = yjsApplicator.applyUpdates(baseState, updateBytes);
            System.out.println("Applied updates, new state size: " + newState.length);

            int newVersion = doc.getVersion() + 1;
            String newS3Key = docId + "-v" + newVersion + ".bin";
            System.out.println("Step 7: Uploading new version: " + newS3Key);
            uploadToS3(newS3Key, newState);
            System.out.println("Upload successful!");

            System.out.println("Step 8: Updating document metadata...");
            doc.setVersion(newVersion);
            doc.setS3Key(newS3Key);
            doc.setS3SyncedSeq(currentUpdateCount);
            documentRepository.save(doc);
            System.out.println("=== SYNC COMPLETED SUCCESSFULLY! Created " + newS3Key + " ===");
        } catch (Exception e) {
            System.err.println("=== SYNC FAILED for docId: " + docId + " ===");
            System.err.println("Error: " + e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Sync failed for " + docId, e);
        }
    }

    private byte[] downloadFromS3(String key) {
        try {
            ResponseBytes<?> objectBytes = s3Client.getObjectAsBytes(GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build());
            return objectBytes.asByteArray();
        } catch (Exception e) {
            return new byte[0]; // Or handle error
        }
    }

    private void uploadToS3(String key, byte[] content) {
        s3Client.putObject(PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build(), RequestBody.fromBytes(content));
    }
}
