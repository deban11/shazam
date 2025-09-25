package com.shazamclone.model;

// Represents a hash match found in the database
public class DataPoint {
    private final int time;
    private final int songId;

    public DataPoint(int songId, int time) {
        this.songId = songId;
        this.time = time;
    }

    public int getTime() {
        return time;
    }

    public int getSongId() {
        return songId;
    }
}