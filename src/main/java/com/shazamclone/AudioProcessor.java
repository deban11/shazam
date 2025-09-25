package com.shazamclone;

import com.shazamclone.model.TimedHash;
import org.jtransforms.fft.DoubleFFT_1D;
import java.util.ArrayList;
import java.util.List;

public class AudioProcessor {

    // Performs FFT on audio data and generates hashes
    public static List<TimedHash> generateFingerprints(byte[] audioBytes) {
        List<TimedHash> timedHashes = new ArrayList<>();
        int totalSamples = audioBytes.length / (Config.SAMPLE_SIZE_IN_BITS / 8);
        int amountPossible = totalSamples / Config.CHUNK_SIZE;

        // For each chunk of audio
        for (int i = 0; i < amountPossible; i++) {
            double[] complexData = new double[Config.CHUNK_SIZE * 2];
            for (int j = 0; j < Config.CHUNK_SIZE; j++) {
                // Convert two bytes to a 16-bit sample
                int byteIndex = (i * Config.CHUNK_SIZE + j) * 2;
                int val = ((audioBytes[byteIndex + 1] & 0xFF) << 8) | (audioBytes[byteIndex] & 0xFF);
                complexData[j * 2] = val; // Real part
                complexData[j * 2 + 1] = 0;   // Imaginary part
            }

            // Apply FFT
            DoubleFFT_1D fft = new DoubleFFT_1D(Config.CHUNK_SIZE);
            fft.complexForward(complexData);

            long hash = createHash(complexData);
            timedHashes.add(new TimedHash(hash, i));
        }
        return timedHashes;
    }

    // Creates a hash based on the highest magnitude frequencies in defined ranges
    private static long createHash(double[] fftResult) {
        double[] highscores = new double[Config.RANGE.length];
        long[] recordPoints = new long[Config.RANGE.length];

        for (int freq = Config.LOWER_LIMIT; freq < Config.UPPER_LIMIT; freq++) {
            // Get magnitude
            double mag = Math.log(Math.sqrt(Math.pow(fftResult[freq*2], 2) + Math.pow(fftResult[freq*2+1], 2)) + 1);

            int index = getIndex(freq);
            if (mag > highscores[index]) {
                highscores[index] = mag;
                recordPoints[index] = freq;
            }
        }
        // Use the hashing formula from the article
        return hash(recordPoints[0], recordPoints[1], recordPoints[2], recordPoints[3]);
    }

    // The hashing function from the article
    private static long hash(long p1, long p2, long p3, long p4) {
        return (p4 - (p4 % Config.FUZ_FACTOR)) * 100_000_000 +
               (p3 - (p3 % Config.FUZ_FACTOR)) * 100_000 +
               (p2 - (p2 % Config.FUZ_FACTOR)) * 100 +
               (p1 - (p1 % Config.FUZ_FACTOR));
    }

    // Finds which frequency range a given frequency belongs to
    private static int getIndex(int freq) {
        int i = 0;
        while (Config.RANGE[i] < freq) {
            i++;
        }
        return i;
    }
}