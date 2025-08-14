/**
 * Represents a record for a single round in the game.
 * Stores information about the player's action, timing, and correctness.
 *
 * The CSV file will have the following columns in this exact order:
 * 
 * uniqueID (long)      - unique identifier for the round (generated at save time)
 * mask (int)           - mask identifier used in the round
 * buttonPressed (boolean) - whether the player pressed the button
 * correctMask (boolean)   - whether the mask was correct
 * time (float)         - time taken by the player in seconds (clamped between 0 and maxTime)
 * playerId (int)       - unique identifier for the player
 * playerName (String)  - name of the player
 * 
 * Example CSV line:
 * 1717691234567,3,true,false,12.34,42,John Doe
 *
 * Each row in the CSV represents a single round played by a player.
 */
package wima2025_exhibit;

public class RoundRecord {
  // Fields
  private static float maxTime = 30f;
  private static final String gamesFile = "round_records.csv"; // File name for saving round records

  private int mask;
  private boolean buttonPressed;
  private boolean correctMask;
  private float time;
  // private float score;
  private Long playerId;
  private String playerName;
  private long uniqueID;

  // Constructor
  public RoundRecord(int mask, boolean buttonPressed, boolean correctMask, float time, Long playerId, String playerName) {
    this.mask = mask;
    this.buttonPressed = buttonPressed;
    this.correctMask = correctMask;

    // Ensure time is between 0 and maxTime
    if (time < 0) {
      this.time = 0f;
    } else if (maxTime > 0 && time > maxTime) {
      this.time = maxTime;
    } else {
      this.time = time;
    }

    this.playerId = playerId;
    this.playerName = playerName;
    // this.score = 0f;
  }

  // Method to generate a unique ID for the round
  public void uniqueID() {
    this.uniqueID = System.currentTimeMillis() + (long) (Math.random() * 1000);
  }

  // Static getter for maxTime
  public static float getMaxTime() {
    return maxTime;
  }

  // Static setter for maxTime
  public static void setMaxTime(float maxTime) {
    RoundRecord.maxTime = maxTime;
  }

  // public static float computeScore(RoundRecord game, float avg) {

  //   float time = game.getTime();
  //   boolean buttonPressed = game.isButtonPressed();
  //   boolean correctMask = game.isCorrectMask();

  //   if (correctMask != buttonPressed) {
  //     return 0;
  //   }

  //   int maxScore = 10;
  //   float threshold = avg / 2;

  //   if (time <= threshold) {
  //     return (float) maxScore;
  //   } else {
  //     float deltaX = maxTime - threshold;
  //     float m = -maxScore / deltaX;
  //     float y = m * (time - threshold) + maxScore;
  //     return (float) Math.max(0, y);
  //   }
  // }

  public void saveToCSV() {
    try (java.io.FileWriter fw = new java.io.FileWriter(gamesFile, true);
        java.io.BufferedWriter bw = new java.io.BufferedWriter(fw);
        java.io.PrintWriter out = new java.io.PrintWriter(bw)) {
      out.println(this.toCSV());
    } catch (java.io.IOException e) {
      e.printStackTrace();
    }
  }

  // Convert to CSV line
  public String toCSV() {
    return String.format("%d,%s,%b,%b,%.2f,%s, %s",uniqueID ,mask, buttonPressed, correctMask, time, playerId, playerName);
  }

  // Optional: Getters if needed externally
  public float getTime() {
    return time;
  }

  public Long getPlayerId() {
    return playerId;
  }

  public boolean isCorrectMask() {
    return correctMask;
  }

  public boolean isButtonPressed() {
    return buttonPressed;
  }

  public int getMask() {
    return mask;
  }

  // public float getScore() {
  //   return score;
  // }

  // public void setScore(float score) {
  //   this.score = score;
  // }
}