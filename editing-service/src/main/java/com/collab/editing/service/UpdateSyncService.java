package com.collab.editing.service;

import com.collab.editing.dto.SyncResponse;
import com.collab.editing.model.YjsUpdate;
import com.collab.editing.repository.YjsUpdateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UpdateSyncService {

    private final YjsUpdateRepository updateRepository;

    @Value("${collaboration.sync.force-reload-threshold:1000}")
    private long forceReloadThreshold;

    // In a real app, we'd fetch this from Document Service or Cassandra
    private static final String CDN_BASE_URL = "http://localhost:4566/collab-documents";

    public UpdateSyncService(YjsUpdateRepository updateRepository) {
        this.updateRepository = updateRepository;
    }

    public SyncResponse getSyncUpdates(UUID docId, long fromSeq) {
        Long maxSeq = updateRepository.findMaxUpdateSeqByDocId(docId);
        long currentSeq = (maxSeq != null) ? maxSeq : 0;

        long gap = currentSeq - fromSeq;

        if (gap > forceReloadThreshold) {
            // Fetch latest version info (mocked here, would come from Document Service)
            int latestVersion = 1; // Mock
            String cdnUrl = CDN_BASE_URL + "/" + docId + "-v" + latestVersion + ".bin";

            return SyncResponse.builder()
                    .forceReload(true)
                    .currentVersion(latestVersion)
                    .cdnUrl(cdnUrl)
                    .build();
        }

        List<YjsUpdate> updates = updateRepository.findByDocIdAndUpdateSeqBetween(docId, fromSeq, currentSeq);

        List<String> encodedUpdates = updates.stream()
                .map(u -> Base64.getEncoder().encodeToString(u.getYjsBinary().array()))
                .collect(Collectors.toList());

        return SyncResponse.builder()
                .forceReload(false)
                .updates(encodedUpdates)
                .build();
    }
}
