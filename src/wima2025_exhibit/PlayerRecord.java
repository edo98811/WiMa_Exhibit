/**
 * Represents a record for a player in the exhibit.
 * Stores information about the player's name, gender, medical training status, and age.
 *
 * The CSV file will have the following columns in this exact order:
 * 
 * uniqueID (long)          - unique identifier for the record (generated at save time)
 * name (String)            - name of the player
 * gender (String)          - gender of the player ("M", "F", "D", or "Unspecified")
 * medicalTraining (boolean)- whether the player has medical training
 * age (int)                - age of the player
 * 
 * Example CSV line:
 * 1717691234567,John Doe,M,true,25
 *
 * Each row in the CSV represents a single player record.
 */

package wima2025_exhibit;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class PlayerRecord {

  // Static field
  public static String playerFile = "players.csv";

  // Instance fields
  private String name;
  private String gender;
  private boolean medicalTraining;
  private int age;

  // Constructor
  public PlayerRecord(String name) {
    this.name = name;
    this.gender = "";
    this.medicalTraining = false;
    this.age = 25;
  }

  // Method: Convert to CSV
  public String toCSV() {
    return String.format("%d,%s,%s,%b,%d", getID(), name, gender, medicalTraining, age);
  }

  // Method: Reset properties
  public void resetProperties() {
    this.gender = "Unspecified";
    this.medicalTraining = false;
    this.age = 0;
  }

  // Method: Set gender
  public void setGender(String gender) {
    if ("M".equals(gender) || "F".equals(gender) || "D".equals(gender)) {
      this.gender = gender;
    } else {
      this.gender = "Unspecified";
    }
  }

  public void setMedicalTraining(boolean medicalTraining) {
    this.medicalTraining = medicalTraining;
  }

  public boolean getMedicalTraining() {
    return medicalTraining;
  }

  public String getGender() {
    return gender;
  }

  public String getName() {
    return name;
  }

  public int getID() {
    // return System.currentTimeMillis() + (long) (Math.random() * 1000);
    return this.hashCode();
  }

  // Method: Get age description
  public String generateAgeText() {
    // return "Wie alt Sind Sie " + age * 1 + " - " + (age + 1) * 1 +
    // " Jahre";
    if (age == 99) {
      return "Wie alt Sind Sie? 99+ Jahre";
    }
    return "Wie alt Sind Sie? " + age + " Jahre";
  }

  public void increaseAge() {
    if (age < 99) {
      age++;
    }
  }

  public void decreaseAge() {
    if (age > 1) {
      age--;
    }
  }

  public void saveToCSV() {
    try (PrintWriter writer = new PrintWriter(new FileWriter(playerFile, true))) {
      writer.println(toCSV());
    } catch (IOException e) {
      System.err.println("Failed to write player info: " + e.getMessage());
    }
  }
}
