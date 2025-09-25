package com.shazamclone.utils;

import com.shazamclone.Config;
import javax.sound.sampled.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

public class AudioUtils {

    // Records audio from the microphone for a given duration
    public static byte[] recordFromMic(int seconds) throws LineUnavailableException, IOException {
        final AudioFormat format = Config.getAudioFormat();
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
        final TargetDataLine line = (TargetDataLine) AudioSystem.getLine(info);

        line.open(format);
        line.start();

        System.out.printf("Listening for %d seconds...%n", seconds);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[line.getBufferSize() / 5];
        long endTime = System.currentTimeMillis() + (seconds * 1000L);

        while (System.currentTimeMillis() < endTime) {
            int count = line.read(buffer, 0, buffer.length);
            if (count > 0) {
                out.write(buffer, 0, count);
            }
        }

        line.stop();
        line.close();
        System.out.println("Finished listening.");
        return out.toByteArray();
    }

    // Reads audio data from a file, converting it to the required format
    public static byte[] readFromFile(File file) throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        AudioInputStream originalStream = AudioSystem.getAudioInputStream(file);
        AudioFormat decodedFormat = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                Config.SAMPLE_RATE,
                Config.SAMPLE_SIZE_IN_BITS,
                Config.CHANNELS,
                Config.CHANNELS * (Config.SAMPLE_SIZE_IN_BITS / 8),
                Config.SAMPLE_RATE,
                false
        );

        AudioInputStream decodedStream = AudioSystem.getAudioInputStream(decodedFormat, originalStream);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = decodedStream.read(buffer)) != -1) {
            out.write(buffer, 0, bytesRead);
        }

        decodedStream.close();
        originalStream.close();
        return out.toByteArray();
    }
}