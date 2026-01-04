package edu.usc.csci310.project.services;

import edu.usc.csci310.project.responses.SoulmateEnemyResponse;
import edu.usc.csci310.project.utils.EncryptionUtils;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SoulmateEnemyService {
    private final Connection connection;
    private final UserSongService userSongService;

    private static final Set<String> STOP_WORDS = Set.of(
            "the", "and", "but", "for", "are", "with", "this", "that", "you", "your",
            "have", "was", "were", "will", "what", "when", "where", "who", "whom",
            "why", "how", "all", "any", "can", "did", "do", "does", "had", "has",
            "he", "her", "him", "his", "i", "if", "in", "into", "is", "it", "its",
            "me", "my", "no", "not", "of", "on", "or", "our", "she", "so", "than",
            "their", "them", "then", "there", "these", "they", "to", "up", "we",
            "which", "would", "a", "an", "at", "be", "by", "from"
    );



    public SoulmateEnemyService(Connection connection, UserSongService userSongService) {
        this.connection = connection;
        this.userSongService = userSongService;
    }

    //boolean findMax checks whether you are trying to find soulmate(true) with most lyric overlap or find Enemy(false) with least lyric overlap
    public SoulmateEnemyResponse findMatch(int userId, boolean isS) throws SQLException {
        int bestMatchOverlap;
        try {
            Set<String> currentWords = getUserLyrics(userId);

            //checking all the suers where their lists are public
            String sql = "SELECT * FROM users WHERE user_id != ? AND favorites_is_private = FALSE";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();


            int bestMatchId = -1;
            String bestMatchUsername = null;
            List<Map<String, Object>> bestMatchFavSongs = new ArrayList<>();
            if(isS) {
                bestMatchOverlap = -1; //ensures that you are always finding maxoverlap
            }
            else {
                bestMatchOverlap = Integer.MAX_VALUE; //ensures you are always find min overlap by looking for the smaller value
            }
            // Iterate through each public user
            while (rs.next()) {
                int compareId = rs.getInt("user_id");
                String compareUsername = EncryptionUtils.decrypt(rs.getString("username"));
                Set<String> compareLyrics = getUserLyrics(compareId);

                //create a copy of the current users list of lyrics in orde rot not modify the original
                Set<String> commonLyrics = new HashSet<>(currentWords);

                //source: https://www.geeksforgeeks.org/arraylist-retainall-method-in-java/
                commonLyrics.retainAll(compareLyrics);
                int overlap = commonLyrics.size();

                if ((isS && overlap > bestMatchOverlap) || (!isS && overlap < bestMatchOverlap)) {
                    bestMatchId = compareId;
                    bestMatchUsername = compareUsername;
                    bestMatchOverlap = overlap;
                    bestMatchFavSongs = userSongService.getSongsByUserId(bestMatchId);
                }
            }

            boolean isMutual = false;
            if (bestMatchId != -1) {
                isMutual = checkMutual(userId, bestMatchId, isS);
            }

            return new SoulmateEnemyResponse(bestMatchUsername, bestMatchFavSongs, isMutual); // Fixed return type
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //gets the arguments to call lyrics api, and formats results into list
    private Set<String> getUserLyrics(int userId) throws SQLException {
        List<Map<String, Object>> userSongs = userSongService.getSongsByUserId(userId);
        Set<String> userLyrics = new HashSet<>(); //using set so that multiple occurrences of a word do not count, just hte first occurrence(unique words)
        Map<String, Integer> wordList = new HashMap<>();
        for (Map<String, Object> song : userSongs) {
            String artist = (String) song.get("artist");
            String title = (String) song.get("song_title");
            String lyrics = fetchLyrics(artist,title);


            String cleanedLyrics = lyrics.toLowerCase().replaceAll("[^a-zA-Z ]", "");
            String[] words = cleanedLyrics.split("\\s+");
            for (String word : words) {
                if (!STOP_WORDS.contains(word) && word.length() > 1) {
                    wordList.put(word, wordList.getOrDefault(word, 0) + 1);
                }
            }
//           userLyrics.addAll(Arrays.asList(words));
        }
        //sort by frequency
        List<Map.Entry<String, Integer>> sortedWords = new ArrayList<>(wordList.entrySet());
        sortedWords.sort((a, b) -> b.getValue() - a.getValue());
        for (int i = 0; i < Math.min(100, sortedWords.size()); i++) {
            userLyrics.add(sortedWords.get(i).getKey());
        }
        return userLyrics;
    }
//lyrics api function
    private String fetchLyrics(String artist, String title) {
        try {
            String apiUrl = "http://localhost:8080/api/lyrics?artist=" +
                    URLEncoder.encode(artist, StandardCharsets.UTF_8) +
                    "&title=" + URLEncoder.encode(title, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .GET()
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return response.body();
            }
        } catch (Exception e) {
            System.err.println("Error fetching lyrics for " + artist + " - " + title);
        }
        return "";
    }

    // Split into two methods for better testability
    private boolean checkMutual(int userId, int bestMatchId, boolean isS) throws SQLException {
        // Calculate overlap between current user and their best match
        int currentOverlap = calculateOverlap(userId, bestMatchId);

        // Get all other users with public favorites
        List<Integer> otherUserIds = getPublicUserIds(bestMatchId);

        // Filter out the current user from the list
        otherUserIds = otherUserIds.stream()
                .filter(id -> id != userId)
                .collect(Collectors.toList());

        // Check if any other user has a better match
        return !hasBetterMatch(otherUserIds, bestMatchId, currentOverlap, isS);
    }

    // Helper method to calculate overlap between two users
    private int calculateOverlap(int userId1, int userId2) throws SQLException {
        Set<String> words1 = getUserLyrics(userId1);
        Set<String> words2 = getUserLyrics(userId2);
        Set<String> intersection = new HashSet<>(words1);
        intersection.retainAll(words2);
        return intersection.size();
    }

    // Helper method to get all users with public favorites except the specified user
    private List<Integer> getPublicUserIds(int excludeUserId) throws SQLException {
        List<Integer> userIds = new ArrayList<>();
        String sql = "SELECT user_id FROM users WHERE user_id != ? AND favorites_is_private = FALSE";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, excludeUserId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    userIds.add(rs.getInt("user_id"));
                }
            }
        }
        return userIds;
    }

    // Helper method to check if any user has a better match
    private boolean hasBetterMatch(List<Integer> userIds, int bestMatchId, int currentOverlap, boolean isS)
            throws SQLException {
        Set<String> matchWords = getUserLyrics(bestMatchId);

        for (int checkId : userIds) {
            int checkOverlap = calculateOverlap(checkId, bestMatchId);

            if ((isS && checkOverlap > currentOverlap) || (!isS && checkOverlap < currentOverlap)) {
                return true; // Found a better match
            }
        }
        return false; // No better match found
    }
}




