package wima2025_exhibit;

import java.io.*;
import java.util.*;
import java.nio.file.*;

/**
 * The CSV file must have the following columns in this exact order:
 * 
 * id (int) - unique identifier for the image
 * path (String) - relative path to the image file
 * organ (String) - which organ is segmented in the image
 * mask_type (String) - type of mask (e.g., correct, wrong organ, too small, etc.)
 * visual_type (String) - visualization type (e.g., outline, filled, etc.)
 * correct (boolean) - whether the mask is correct or not
 * 
 * Example CSV line:
 * 123,images/lung1.png,lung,correct,outline,true
 */

public class ImageManager {
  // Fields
  private static String csvPath = "images.csv"; // File name for saving image data
  private HashMap<Integer, ArrayList<String>> imagesById = new HashMap<>();
  private final Random random = new Random();

  /**
   * Reads image data from the CSV file and populates the imagesById map.
   * Each line is parsed and stored with the image id as the key.
   */
  public void readImages() {
    System.out.println("Working directory: " + System.getProperty("user.dir"));
      try {
          List<String> lines = Files.readAllLines(Paths.get(csvPath));

          for (String line : lines) {
              System.out.println(line); // Print each read line
              if (line.trim().isEmpty()) continue;

              String[] parts = line.split(",");
              if (parts.length != 6) continue;  // Skip malformed lines

              int id = Integer.parseInt(parts[0].trim());

              ArrayList<String> imageData = new ArrayList<>();
              // Store remaining attributes (excluding id)
              for (int i = 1; i < parts.length; i++) {
                  imageData.add(parts[i].trim());
              }

              imagesById.put(id, imageData);
          }
      } catch (IOException e) {
          System.err.println("Error reading images from CSV: " + e.getMessage());
      }
  }

  /**
   * Returns the id of a random image from the loaded images.
   * @return random image id, or 0 if no images are loaded
   */
  public int getRandomImage() {
      if (imagesById.isEmpty()) return 0;

      List<Integer> keys = new ArrayList<>(imagesById.keySet());
      int randomKey = keys.get(random.nextInt(keys.size()));

      return randomKey; // Return the id of the random image
  }

  /**
   * Returns the file path of the image with the given id.
   * @param id image id
   * @return image path as a String, or null if not found
   */
  public String getImagePath(int id) {
    ArrayList<String> imageData = imagesById.get(id);
    if (imageData == null || imageData.isEmpty()) {
      return null;
    }
    return imageData.get(0); // path is the first element after id
  }

  /**
   * Checks if the mask for the given image id is marked as correct.
   * @param id image id
   * @return true if mask is correct, false otherwise
   */
  public boolean isMaskCorrect(int id) {
    ArrayList<String> imageData = imagesById.get(id);
    if (imageData == null || imageData.size() < 5) {
      return false;
    }
    return Boolean.parseBoolean(imageData.get(4)); // 'correct' is the last element
  }

  /**
   * Determines if the user's guess (buttonPressed) matches the actual correctness of the mask.
   * @param buttonPressed user's guess (true if they think mask is correct)
   * @param maskId id of the mask/image
   * @return true if guess is correct, false otherwise
   */
  public boolean isGuessCorrect(boolean buttonPressed, int maskId) {
      ArrayList<String> imageData = imagesById.get(maskId);
      boolean correctMask = Boolean.parseBoolean(imageData.get(4)); //'correct' is the last element
    
      if (buttonPressed && correctMask || !buttonPressed && !correctMask) {
          return true; // If buttonPressed and correctMask match ie the person guessed correctly
      } else {
          return false; // Either button pressed incorrectly or not pressed when it should be
      }
  }
}