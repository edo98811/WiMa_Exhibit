/**
 * Represents a record for a single round in the game.
 * Stores information about the player's action, timing, and correctness.
 *
 * The CSV file will have the following columns in this exact order:
 * 
 * roundID (int)      - identifier for the round 
 * imageID (int)           - mask identifier used in the round
 * buttonPressed (boolean) - which button the player pressed (Ja oder nein)
 * correctMask (boolean)   - whether the mask was the right one or the wrong one
 * time (float)         - time taken by the player in seconds 
 * playerID (int)       - unique identifier for the player
 * playerName (String)  - name of the player
 * 
 * Example CSV line:
 * 1717691234567,3,true,false,12.34,42,John Doe
 *
 * Each row in the CSV represents a single round played by a player.
 */
package wima2025_exhibit;

import java.util.Locale;

public class RoundRecord {

  // Fields
  private static float maxTime = 30f;
  private static final String gamesFile = "round_records.csv"; // File name for saving round records
  private int mask;
  private boolean buttonPressed;
  private boolean correctMask;
  private float time;
  private int playerId;
  private String playerName;
  private int roundID;

  // Constructor
  public RoundRecord(int mask, boolean buttonPressed, boolean correctMask, float time, int playerId,
      String playerName) {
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
    this.roundID = getID();
  }

  // Method to generate a unique ID for the round
  public int getID() {
    // this.uniqueID = System.currentTimeMillis() + (long) (Math.random() * 1000);
    return Math.abs(this.hashCode());
  }

  // Static getter for maxTime
  public static float getMaxTime() {
    return maxTime;
  }

  // Save the round record to CSV file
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
    return String.format(Locale.US, "%d,%s,%b,%b,%.2f,%s,%s", roundID, mask, buttonPressed, correctMask, time, playerId,
        playerName);
  }
}