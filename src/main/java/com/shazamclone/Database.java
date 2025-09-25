package com.shazamclone;

import com.shazamclone.model.DataPoint;
import com.shazamclone.model.TimedHash;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Database {
    // Maps a hash to a list of DataPoints (where that hash occurred)
    private final Map<Long, List<DataPoint>> hashDatabase = new HashMap<>();
    // Maps a song ID to its name
    private final Map<Integer, String> songIdToNameMap = new HashMap<>();
    private int nextSongId = 0;

    public void addSong(String songName, List<TimedHash> hashes) {
        int songId = nextSongId++;
        songIdToNameMap.put(songId, songName);

        for (TimedHash timedHash : hashes) {
            hashDatabase.computeIfAbsent(timedHash.getHash(), k -> new ArrayList<>())
                        .add(new DataPoint(songId, timedHash.getTime()));
        }
        System.out.println("Indexed: " + songName);
    }

    public String findBestMatch(List<TimedHash> recordingHashes) {
        // Maps songId -> (Map of offset -> count)
        Map<Integer, Map<Integer, Integer>> matchMap = new HashMap<>();

        for (TimedHash recHash : recordingHashes) {
            List<DataPoint> dbPoints = hashDatabase.get(recHash.getHash());
            if (dbPoints == null) continue;

            for (DataPoint dbPoint : dbPoints) {
                int offset = dbPoint.getTime() - recHash.getTime();
                Map<Integer, Integer> offsetMap = matchMap.computeIfAbsent(dbPoint.getSongId(), k -> new HashMap<>());
                offsetMap.put(offset, offsetMap.getOrDefault(offset, 0) + 1);
            }
        }

        // Find the song with the highest number of consistent offsets
        int bestSongId = -1;
        int maxMatches = 0;
        for (Map.Entry<Integer, Map<Integer, Integer>> songEntry : matchMap.entrySet()) {
            int currentMax = Collections.max(songEntry.getValue().values());
            if (currentMax > maxMatches) {
                maxMatches = currentMax;
                bestSongId = songEntry.getKey();
            }
        }

        if (bestSongId != -1) {
            System.out.println("\n--- Match Results ---");
            System.out.printf("Best match: %s with %d matches.\n", songIdToNameMap.get(bestSongId), maxMatches);
            printTopMatches(matchMap, 5);
            return songIdToNameMap.get(bestSongId);
        }

        return "No match found.";
    }


    private void printTopMatches(Map<Integer, Map<Integer, Integer>> matchMap, int topN) {
        Map<String, Integer> songScores = matchMap.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> songIdToNameMap.get(entry.getKey()),
                        entry -> Collections.max(entry.getValue().values())
                ));

        System.out.println("Top " + topN + " matches:");
        songScores.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(topN)
                .forEach(entry -> System.out.printf("- %s (%d matches)\n", entry.getKey(), entry.getValue()));
    }
}