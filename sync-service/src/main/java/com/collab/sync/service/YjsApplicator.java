package com.collab.sync.service;

import org.springframework.stereotype.Service;

import java.nio.ByteBuffer;
import java.util.List;

@Service
public class YjsApplicator {

    public byte[] applyUpdates(byte[] baseState, List<byte[]> updates) {
        int totalSize = baseState.length;
        for (byte[] update : updates) {
            totalSize += update.length;
        }

        byte[] result = new byte[totalSize];
        int offset = 0;

        System.arraycopy(baseState, 0, result, offset, baseState.length);
        offset += baseState.length;

        for (byte[] update : updates) {
            System.arraycopy(update, 0, result, offset, update.length);
            offset += update.length;
        }

        System.out.println("YjsApplicator: Combined " + baseState.length + " bytes base + " +
                updates.size() + " updates = " + result.length + " bytes total");

        return result;
    }
}
