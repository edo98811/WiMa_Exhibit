package wima2025_exhibit;

import java.io.*;
import java.util.*;
import java.util.stream.*;

/**
 * The CSV file must have the following columns in this exact order:
 *
 * id (int) - unique identifier for the mask
 * path (String) - relative path to the image file
 * mask_path (String) - relative path to the mask file
 * organ (String) - which organ is segmented in the image
 * mask_type (String) - type of mask (e.g., correct, wrong organ, too small,
 * etc.)
 * visual_type (String) - visualization type (e.g., outline, filled, etc.)
 * correct (boolean) - whether the mask is correct or not
 *
 * Example CSV line:
 * 123,images/lung.png,images/lung_segmented.png,lung,correct,outline,true
 *
 * The ArrayList<String> for each image id contains:
 * [0] patientID (image file path)
 * [1] path (image file path)
 * [2] mask_path (mask file path)
 * [3] organ
 * [4] mask_type
 * [5] visual_type
 * [6] correct (as string "true"/"false")
 *
 * Images are stored in a HashMap with the id as the key and an ArrayList of the
 * properties as the value.
 */

public class ImageManager {
  // Fields
  private static String csvPath = "images_reorganized.csv"; // File name for saving image data
  private HashMap<Integer, ArrayList<String>> imagesById = new HashMap<>();
  private final Random random = new Random();

  private static int LINE_LENGTH = 8; // Number of columns in the CSV file
  private static int MASK_PATH = 2;
  private static int IMAGE_PATH = 1;
  private static int CORRECT_MASK = 6;
  private static int ORGAN = 3;

  // Reads image data from the CSV file and populates the imagesById map.
  // Each line is parsed and stored with the image id as the key.
public void readImages() {
    try (InputStream in = getClass().getResourceAsStream(csvPath)) {
        if (in == null) {
            System.err.println("CSV resource not found: " + csvPath);
            System.exit(1);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            reader.lines()
                .filter(line -> !line.trim().isEmpty()) // Remove empty lines
                .map(line -> line.split(","))           // Split each line into columns
                .filter(parts -> parts.length == LINE_LENGTH) // Keep only valid rows
                .forEach(parts -> {
                    int id = Integer.parseInt(parts[0].trim());
                    List<String> imageData = Arrays.stream(parts, 1, parts.length)
                        .map(String::trim)
                        .collect(Collectors.toList());
                    imagesById.put(id, new ArrayList<>(imageData));
                });
        }
    } catch (IOException e) {
        System.err.println("Error reading images from CSV: " + e.getMessage());
        System.exit(1);
    }

    if (imagesById.isEmpty()) {
        System.err.println("No images found in the CSV file or file is empty or wrongly structured.");
        System.exit(1);
    } else {
        System.out.println("Images loaded successfully. Total images: " + imagesById.size());
    }

    ImagesFoundHead();
}


  public void ImagesFoundHead() {
    int count = 0;
    for (Map.Entry<Integer, ArrayList<String>> entry : imagesById.entrySet()) {
      int key = entry.getKey();
      ArrayList<String> value = entry.getValue();
      System.out.println(String.format("%d: %s", key, value));
      count ++;
      if (count == 5) break;
    }
  }

  // Returns the id of a random image from the loaded images.
  public int getRandomImage() {
    List<Integer> keys = new ArrayList<>(imagesById.keySet());
    int randomKey = keys.get(random.nextInt(keys.size()));

    return randomKey; // Return the id of the random image
  }

  // Returns the mask path of the image with the given id.
  public String getMaskPath(int id) {
    ArrayList<String> imageData = imagesById.get(id);
    return imageData.get(MASK_PATH); // mask path is the second element after id
  }

  // Returns the file path of the image with the given id.
  public String getImagePath(int id) {
    ArrayList<String> imageData = imagesById.get(id);
    return imageData.get(IMAGE_PATH); // path is the first element after id
  }

  // Checks if the mask for the given image id is marked as correct.
  public boolean isMaskCorrect(int id) {
    ArrayList<String> imageData = imagesById.get(id);
    if (imageData == null || imageData.size() < 5) {
      return false;
    }
    return Boolean.parseBoolean(imageData.get(CORRECT_MASK)); // 'correct' is the last element
  }

  //gets organ name
  public String getOrgan(int id) {
     ArrayList<String> imageData = imagesById.get(id);
     if (imageData != null && imageData.size() > ORGAN) {
       return imageData.get(ORGAN);
     }
     return null;
   }

  // Determines if the user's guess (buttonPressed) matches the actual correctness
  // of the mask.
  public boolean isGuessCorrect(boolean buttonPressed, int maskId) {
    ArrayList<String> imageData = imagesById.get(maskId);
    boolean correctMask = Boolean.parseBoolean(imageData.get(4)); // 'correct' is the last element

    if (buttonPressed && correctMask || !buttonPressed && !correctMask) {
      return true; // If buttonPressed and correctMask match ie the person guessed correctly
    } else {
      return false; // Either button pressed incorrectly or not pressed when it should be
    }
  }
}
