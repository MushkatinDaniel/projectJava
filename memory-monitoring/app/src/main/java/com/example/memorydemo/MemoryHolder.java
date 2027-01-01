package com.example.memorydemo;

import java.util.ArrayDeque;
import java.util.Deque;


public class MemoryHolder {


    static final int CHUNK_BYTES = 256 * 1024 - 16;
    private static final int CHUNKS_PER_MB = 4;

    private final Deque<byte[]> chunks = new ArrayDeque<>();
    private final int limitMb;

    public MemoryHolder(long maxHeapBytes, double maxFraction) {
        this.limitMb = (int) (maxHeapBytes * maxFraction / (1024 * 1024));
    }


    public synchronized int allocate(int mb) {
        int toAdd = Math.max(0, Math.min(mb, limitMb - retainedMb()));
        for (int i = 0; i < toAdd * CHUNKS_PER_MB; i++) {
            chunks.push(new byte[CHUNK_BYTES]);
        }
        return toAdd;
    }

    public synchronized void clear() {
        chunks.clear();

        System.gc();
    }

    public synchronized long retainedBytes() {
        return (long) chunks.size() * CHUNK_BYTES;
    }

    public synchronized int retainedMb() {
        return chunks.size() / CHUNKS_PER_MB;
    }

    public int limitMb() {
        return limitMb;
    }
}
