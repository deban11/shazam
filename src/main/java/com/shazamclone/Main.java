package com.shazamclone;

import com.shazamclone.model.TimedHash;
import com.shazamclone.utils.AudioUtils;
import com.shazamclone.utils.FileUtils;
import java.io.File;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Database db = new Database();
        Scanner scanner = new Scanner(System.in);

        System.out.println("--- Shazam Clone ---");

        while (true) {
            System.out.println("\nChoose an option:");
            System.out.println("1. Index a directory of MP3s");
            System.out.println("2. Identify a song from the microphone");
            System.out.println("3. Exit");
            System.out.print("> ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1":
                        System.out.print("Enter the path to your music directory: ");
                        String dirPath = scanner.nextLine();
                        File musicDir = new File(dirPath);
                        if (!musicDir.isDirectory()) {
                            System.out.println("Error: Not a valid directory.");
                            continue;
                        }
                        indexDirectory(db, musicDir);
                        break;
                    case "2":
                        identifySong(db);
                        break;
                    case "3":
                        System.out.println("Exiting.");
                        return;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (Exception e) {
                System.err.println("An error occurred: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private static void indexDirectory(Database db, File directory) {
        System.out.println("Finding MP3 files...");
        List<File> mp3Files = FileUtils.findMp3Files(directory);
        System.out.printf("Found %d MP3 files. Starting indexing...\n", mp3Files.size());

        for (File file : mp3Files) {
            try {
                byte[] audioBytes = AudioUtils.readFromFile(file);
                List<TimedHash> hashes = AudioProcessor.generateFingerprints(audioBytes);
                db.addSong(file.getName(), hashes);
            } catch (Exception e) {
                System.err.printf("Could not process file %s: %s\n", file.getName(), e.getMessage());
            }
        }
        System.out.println("Finished indexing.");
    }

    private static void identifySong(Database db) throws Exception {
        byte[] recording = AudioUtils.recordFromMic(10); // Record for 10 seconds
        List<TimedHash> recordingHashes = AudioProcessor.generateFingerprints(recording);
        
        long startTime = System.currentTimeMillis();
        String result = db.findBestMatch(recordingHashes);
        long endTime = System.currentTimeMillis();
        
        System.out.printf("\nFinal prediction: %s\n", result);
        System.out.printf("Matching took: %d ms\n", (endTime - startTime));
    }
}