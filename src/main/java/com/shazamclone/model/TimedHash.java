package com.shazamclone.model;

// Represents a hash generated at a specific time in a recording
public class TimedHash {
    private final long hash;
    private final int time;

    public TimedHash(long hash, int time) {
        this.hash = hash;
        this.time = time;
    }

    public long getHash() {
        return hash;
    }

    public int getTime() {
        return time;
    }
}