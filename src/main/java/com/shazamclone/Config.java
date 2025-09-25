package com.shazamclone;

import javax.sound.sampled.AudioFormat;

public class Config {

    // Audio settings
    public static final float SAMPLE_RATE = 44100;
    public static final int SAMPLE_SIZE_IN_BITS = 16; // Using 16-bit for better quality
    public static final int CHANNELS = 1; // Mono
    public static final boolean SIGNED = true;
    public static final boolean BIG_ENDIAN = true;

    public static AudioFormat getAudioFormat() {
        return new AudioFormat(SAMPLE_RATE, SAMPLE_SIZE_IN_BITS, CHANNELS, SIGNED, BIG_ENDIAN);
    }

    // FFT settings
    public static final int CHUNK_SIZE = 4096; // Size of the FFT window

    // Fingerprinting settings inspired by the article
    public static final int LOWER_LIMIT = 40;
    public static final int UPPER_LIMIT = 300;
    public static final int[] RANGE = new int[]{40, 80, 120, 180, UPPER_LIMIT + 1};

    // Hashing settings
    public static final int FUZ_FACTOR = 2; // Error-correction factor
}