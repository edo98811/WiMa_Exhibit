package wima2025_exhibit;

import java.util.*;

public class SessionRecord {

  // Fields
  private float totTimes = 0f;
  private HashMap<Long, GameRecord> gameRecords = new HashMap<>();
  private String gameFile = "game_records.csv"; // File name for saving game records
  private long sessionIdentifier = 1_000_000L; // idea so that we can store unique game ids across sessions

  // Constructor
  public SessionRecord(int sessionIdentifier) {

    this.sessionIdentifier = (long) sessionIdentifier * 1_000_000L;
    gameFile = "game_records_" + sessionIdentifier + ".csv";
  }

  public long getSessionIdentifier() {
    return sessionIdentifier;
  }

  // Method: Get average time
  public float getAvg() {
    if (gameRecords.isEmpty()) {
      return 5.0f;
    } else {
      return totTimes / gameRecords.size();
    }
  }

  // Method: Update scores for all games based on the function that we decided together
  public void updateScores() {
    float avg = getAvg();
    System.out.println("Average time: " + avg);

    for (GameRecord game : gameRecords.values()) {
      float score = GameRecord.computeScore(game, avg);
      game.setScore(score);
    }
  }

  // Method: Add new games (more than one at a time, only at the end of the session of a player, to not save what is not needed)
  public void addGames(HashMap<Long, GameRecord> newGames) {
    for (Map.Entry<Long, GameRecord> entry : newGames.entrySet()) {
      long gameId = entry.getKey();
      GameRecord game = entry.getValue();

      gameRecords.put(gameId, game);
      totTimes += game.getTime();
    }
  }

  // Method: Save session to CSV
  public void saveToCSV() {
    try (java.io.FileWriter writer = new java.io.FileWriter(gameFile)) {
      for (Map.Entry<Long, GameRecord> entry : gameRecords.entrySet()) {
        Long key = entry.getKey();
        GameRecord game = entry.getValue();
        writer.write(key + "," + game + "\n");
      }
    } catch (java.io.IOException e) {
      e.printStackTrace();
    }
  }

  public HashMap<Long, GameRecord> getGameRecords() {
    return gameRecords;
  }

  public float getTotTimes() {
    return totTimes;
  }
}
