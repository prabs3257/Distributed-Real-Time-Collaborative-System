package com.collab.editing.dto;

import com.collab.editing.model.YjsUpdate;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SyncResponse {
    private boolean forceReload;
    private int currentVersion;
    private String cdnUrl;
    private List<String> updates; // Base64 encoded updates
}
