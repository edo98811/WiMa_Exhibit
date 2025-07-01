package wima2025_exhibit;

import java.awt.Color;
import java.util.List;
import java.util.ArrayList;

class Player {
  public int age_group;
  public String name;
  public String gender;
  public double score;
  public boolean medical_training;

  public Player(String name) {
    this.age_group = 0;
    this.gender = "unknown";
    this.name = name;
    this.score = 0;
    this.medical_training = false;
  }

  public void saveToFile(String filename) {
    try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(filename, true))) {
      // Write the player data as a CSV line
      writer.println(age_group + "," + gender + "," + score + "," + name + "," + medical_training);
    } catch (java.io.IOException e) {
      System.err.println("Error saving player data: " + e.getMessage());
    }
  }

  public String generateAgeText() {
    return "Wie alt bist du? " + age_group * 5 + " - " + (age_group + 1) * 5 + " Jahre";
  }
}

// import org.json.JSONArray;
// import org.json.JSONObject;

public class Main {
  /**
   * Einstiegspunkt des Programms.
   * 
   * @param args Kommandozeilenparameter
   */

  // Constants
  public static final double max_game_time = 30.0; // Maximum game time in seconds
  public static final String fileName = "game1.csv"; // File name for saving game data
  public static final int games_per_session = 5; // Number of games per player
  public static final int update_frequency = 50; // How often to update the game state in milliseconds

  // Possible names.. to add
  public static final String[] possibleNames = { "Gutenberg", "Curie" };
  public static final String[] possibleAdjectives = { "schnell", "klug" };

  // Define spielfeld
  public static final Spielfeld spielfeld = new Spielfeld();

  // Images and masks list
  public static final List<String> availableImages = new ArrayList<>();
  public static final String[] availableMasksTypes = { "Overlay", "Outline" };
  public static final String[] availableMasksOptions = { "Oversized", "Wrong_mask", "Undersized" };
  public static final String image_format = ".png";

  // Constants for layout
  public static final int screenCenterX = 540;
  public static final int buttonWidth = 200;
  public static final int buttonHeight = 100;
  public static final int startY = 200;
  public static final int verticalSpacing = 120;
  public static final int checkboxSize = 50;
  public static final int imageWidth = 113;
  public static final int imageHeight = 202;

  // Screen 1
  public static final Spielobjekt agePlus = new Spielobjekt();
  public static final Spielobjekt ageMinus = new Spielobjekt();
  public static final Spielobjekt ageText = new Spielobjekt();
  public static final Spielobjekt genderText = new Spielobjekt();
  public static final Spielobjekt genderF = new Spielobjekt();
  public static final Spielobjekt genderM = new Spielobjekt();
  public static final Spielobjekt genderD = new Spielobjekt();
  public static final Spielobjekt medicalTrainingCheckBox = new Spielobjekt();
  public static final Spielobjekt medicalTrainingText = new Spielobjekt();
  public static final Spielobjekt buttonStart = new Spielobjekt();

  // Screen 2
  public static final Spielobjekt textDescription = new Spielobjekt();
  public static final Spielobjekt arrowRight = new Spielobjekt();
  public static final Spielobjekt arrowLeft = new Spielobjekt();
  public static final Spielobjekt image = new Spielobjekt();
  public static final Spielobjekt buttonNext = new Spielobjekt();

  // Screen 3
  public static final Spielobjekt textFrage = new Spielobjekt();
  public static final Spielobjekt imageSegmented = new Spielobjekt();
  public static final Spielobjekt timerText = new Spielobjekt();
  public static final Spielobjekt buttonNein = new Spielobjekt();
  public static final Spielobjekt buttonJa = new Spielobjekt();

  // Screen 4
  public static final Spielobjekt dankeText = new Spielobjekt();

  // Timer
  public static double elapsed_time = 0.0f; // Placeholder for elapsed time

  public static void main(String[] args) {

    // Screen1 objects
    // Spielobjekt agePlus = new Spielobjekt();
    agePlus.bildname = "graphics/button_plus.png";
    agePlus.breite = checkboxSize;
    agePlus.höhe = checkboxSize;

    // Spielobjekt ageMinus = new Spielobjekt();
    ageMinus.bildname = "graphics/button_minus.png";
    ageMinus.breite = checkboxSize;
    ageMinus.höhe = checkboxSize;

    // Spielobjekt ageText = new Spielobjekt();
    ageText.text = "Wie alt bist du? 0";
    ageText.textgrosse = 40f;
    ageText.breite = 400;
    ageText.höhe = 50;

    // Spielobjekt genderF = new Spielobjekt();
    genderF.bildname = "graphics/button_female_unselected.png";
    // genderF.text = "Weiblich";
    genderF.breite = buttonWidth;
    genderF.höhe = buttonHeight;

    // Spielobjekt genderM = new Spielobjekt();
    genderM.bildname = "graphics/button_male_unselected.png";
    // genderM.text = "Männlich";
    genderM.breite = buttonWidth;
    genderM.höhe = buttonHeight;

    // Spielobjekt genderD = new Spielobjekt();
    genderD.bildname = "graphics/button_divers_unselected.png";
    // genderD.text = "Divers";
    genderD.breite = buttonWidth;
    genderD.höhe = buttonHeight;

    // Spielobjekt medicalTrainingCheckBoxFalse = new Spielobjekt();
    medicalTrainingCheckBox.bildname = "graphics/checkbox_unchecked.png";
    medicalTrainingCheckBox.breite = checkboxSize;
    medicalTrainingCheckBox.höhe = checkboxSize;

    // Spielobjekt medicalTrainingText = new Spielobjekt();
    medicalTrainingText.text = "Haben Sie eine medizinische Ausbildung?";
    medicalTrainingText.textgrosse = 20f;
    medicalTrainingText.breite = checkboxSize;
    medicalTrainingText.höhe = checkboxSize;

    // Spielobjekt buttonStart = new Spielobjekt();
    buttonStart.bildname = "graphics/button_start.png";
    buttonStart.breite = buttonWidth;
    buttonStart.höhe = buttonHeight;

    // Screen 1 positions
    // Age Text
    ageText.positionX = screenCenterX - 300;
    ageText.positionY = startY + 30;

    // Age Minus Button (Left of Age Text)
    ageMinus.positionX = screenCenterX + 450;
    ageMinus.positionY = startY;

    // Age Plus Button (Right of Age Text)
    agePlus.positionX = screenCenterX + 550;
    agePlus.positionY = startY;

    // Gender Text
    // genderText.positionX = screenCenterX - buttonWidth / 2;
    // genderText.positionY = startY + 2 * verticalSpacing;

    // Gender Buttons (F, M, D) spaced horizontally
    genderF.positionX = screenCenterX - 20 - buttonWidth;
    genderF.positionY = startY + verticalSpacing;

    genderM.positionX = screenCenterX;
    genderM.positionY = startY + verticalSpacing;

    genderD.positionX = screenCenterX + 20 + buttonWidth;
    genderD.positionY = startY + verticalSpacing;

    // Medical Training Text
    medicalTrainingText.positionX = screenCenterX - 300;
    medicalTrainingText.positionY = startY + 3 * verticalSpacing + 30;

    // Checkbox (aligned left of text)
    medicalTrainingCheckBox.positionX = screenCenterX + 220;
    medicalTrainingCheckBox.positionY = startY + 3 * verticalSpacing;

    // Start Button (near bottom)
    buttonStart.positionX = screenCenterX;
    buttonStart.positionY = startY + 4 * verticalSpacing;

    // Screen 2
    // Spielobjekt textDescription = new Spielobjekt();
    textDescription.text = "Task beschreibung...";
    textDescription.textgrosse = 30f;
    textDescription.breite = 400;
    textDescription.höhe = 100;

    // Spielobjekt arrowRight = new Spielobjekt();
    arrowRight.bildname = "graphics/arrow_right.png";
    arrowRight.text = "Rechts";
    arrowRight.textgrosse = 30f;
    arrowRight.breite = 100;
    arrowRight.höhe = 50;

    // Spielobjekt arrowLeft = new Spielobjekt();
    arrowLeft.bildname = "graphics/arrow_left.png";
    arrowLeft.text = "Links";
    arrowLeft.textgrosse = 30f;
    arrowLeft.breite = 100;
    arrowLeft.höhe = 50;

    // Spielobjekt image = new Spielobjekt();
    image.bildname = "Test.png";
    image.breite = imageWidth;
    image.höhe = imageHeight;

    // Spielobjekt buttonNext = new Spielobjekt();
    buttonNext.bildname = "graphics/button_next.png";
    buttonNext.breite = buttonWidth;
    buttonNext.höhe = buttonHeight;

    // Positioning for Screen 2
    // Image on the left side
    image.positionX = screenCenterX - imageWidth; // Padding from left edge
    image.positionY = startY + 100; // Adjust for centering

    // Arrows at top-left and top-right of the image
    arrowLeft.positionX = image.positionX - arrowLeft.breite - 10; // 40 - 50 - 10 = -20 (adjust if needed)
    arrowLeft.positionY = image.positionY;

    arrowRight.positionX = image.positionX + image.breite + 10; // 40 + 750 + 10 = 800
    arrowRight.positionY = image.positionY;

    // Text to the right of the image
    textDescription.positionX = arrowRight.positionX + 200; // 800 + 10 = 810
    textDescription.positionY = startY + 50; // Align with image top

    // Reduce width to fit within screen
    textDescription.breite = 250; // max safe width: 1080 - 810 = 270

    // Next button at bottom center
    buttonNext.positionX = screenCenterX; // 540 - 100 = 440
    buttonNext.positionY = startY + 4 * verticalSpacing;

    // Screen 3
    // Spielobjekt textFrage = new Spielobjekt();
    textFrage.text = "Identifiziert diese Maske die gewünschten \nBereiche des MRT-Bildes genau?";
    textFrage.textgrosse = 20f;
    textFrage.textfarbe = Color.BLACK;
    textFrage.positionX = 1000;
    textFrage.positionY = 300;

    // Spielobjekt imageSegmented = new Spielobjekt();
    imageSegmented.bildname = "Test.png";
    imageSegmented.breite = imageWidth;
    imageSegmented.höhe = imageHeight;

    // Spielobjekt timer = new Spielobjekt();
    timerText.text = "Timer";
    timerText.textgrosse = 20f;
    timerText.breite = 200;
    timerText.höhe = 50;

    // Spielobjekt buttonNein = new Spielobjekt();
    buttonNein.bildname = "graphics/button_nein.png";
    buttonNein.breite = buttonWidth;
    buttonNein.höhe = buttonHeight;

    // Spielobjekt buttonJa = new Spielobjekt();
    buttonJa.bildname = "graphics/button_ja.png";
    buttonJa.breite = buttonWidth;
    buttonJa.höhe = buttonHeight;

    // Positioning for Screen 3
    // Timer in top-right corner
    timerText.positionX = 1080 - timerText.breite - 20; // Right-aligned with 20px margin
    timerText.positionY = 20;

    // Image on the left side, vertically centered-ish
    imageSegmented.positionX = 40; // Padding from left
    imageSegmented.positionY = 300; // Adjust for centering

    // Text to the right of the image, top-aligned with image
    textFrage.positionX = imageSegmented.positionX + imageSegmented.breite + 20; // 40 + 750 + 20 = 810
    textFrage.positionY = imageSegmented.positionY;
    textFrage.breite = 250; // Fits in 1080 - 810 = 270px
    textFrage.höhe = 100;

    // Buttons below the text (side by side)
    buttonNein.positionX = textFrage.positionX; // Align left with text
    buttonNein.positionY = textFrage.positionY + textFrage.höhe + 40; // Space below text

    buttonJa.positionX = buttonNein.positionX + buttonNein.breite + 20; // Next to Nein
    buttonJa.positionY = buttonNein.positionY;

    // Screen 4
    dankeText.text = "Danke für deine Teilnahme!\nDrücke den linken Pfeil für ein neues Spiel.";
    dankeText.positionX = screenCenterX - 200;
    dankeText.positionY = 800;

    // Setup the game
    loadImagesAndMasks();
    Player currentPlayer = newGame();
    boolean timer = false;
    int current_game = 0; // Placeholder for current game number

    spielfeld.zeichnen(); // call the Zeichen function

    // Hauptschleife
    while (true) {

      // Secret button to start a new game
      if (spielfeld.linksGedrückt) {
        currentPlayer = newGame();
      }

      // WHen the mouse is clicked
      if (spielfeld.linksGeklickt) {

        // Screen 1
        // Select and show age
        if (isSpielobjektBeiMaus(agePlus)) {
          currentPlayer.age_group++;
          ageText.text = currentPlayer.generateAgeText();
        }
        if (isSpielobjektBeiMaus(ageMinus)) {
          if (currentPlayer.age_group > 0) {
            currentPlayer.age_group--;
          }
          ageText.text = currentPlayer.generateAgeText();
        }

        // Update Gender
        if (isSpielobjektBeiMaus(genderD)) {
          currentPlayer.gender = "D";

          genderF.bildname = "graphics/button_female_unselected.png";
          genderM.bildname = "graphics/button_male_unselected.png";
          genderD.bildname = "graphics/button_divers_selected.png";
        }
        if (isSpielobjektBeiMaus(genderM)) {
          currentPlayer.gender = "M";

          genderF.bildname = "graphics/button_female_unselected.png";
          genderD.bildname = "graphics/button_divers_unselected.png";
          genderM.bildname = "graphics/button_male_selected.png";
        }
        if (isSpielobjektBeiMaus(genderF)) {
          currentPlayer.gender = "F";

          genderM.bildname = "graphics/button_male_unselected.png";
          genderD.bildname = "graphics/button_divers_unselected.png";
          genderF.bildname = "graphics/button_female_selected.png";
        }

        // Training in medicine
        if (isSpielobjektBeiMaus(medicalTrainingCheckBox)) {

          if (currentPlayer.medical_training == false) {
            medicalTrainingCheckBox.bildname = "graphics/checkbox_checked.png";
            currentPlayer.medical_training = true;
          } else {
            medicalTrainingCheckBox.bildname = "graphics/checkbox_unchecked.png";
            currentPlayer.medical_training = false;
          }
        }

        // Start the game
        if (isSpielobjektBeiMaus(buttonStart)) {
          if (!(currentPlayer.age_group == 0 || currentPlayer.gender.equals("unknown"))) {

            deleteObjScreen1();
            addObjsScreen2();
            setRandomImageAndMask(); // Set a random image and mask for the game

          }

        }

        // Logic for screen 2
        if (isSpielobjektBeiMaus(buttonNext)) {
          deleteObjScreen2();
          addObjsScreen3();

          // Start timer
          startTimer();
          timer = true;
        }

        // Logic for screen 3
        if (isSpielobjektBeiMaus(buttonJa)) {
          deleteObjScreen3();
          addObjsScreen2();
          timer = false;
          current_game++;

          currentPlayer.score += computeScore(isMaskCorrect(imageSegmented.bildname)); // Increment score if the mask is
                                                                                       // correct
          setRandomImageAndMask();
        }

        if (isSpielobjektBeiMaus(buttonNein)) {
          deleteObjScreen3();
          addObjsScreen2();
          timer = false;
          current_game++;

          currentPlayer.score += computeScore(!isMaskCorrect(imageSegmented.bildname)); // Increment score if the mask
                                                                                        // is not correct
          setRandomImageAndMask();
        }
      }

      // Logic for timer
      if (timer == true) {
        // Update elapsed time
        elapsed_time += update_frequency / 1000f; // Update the loop time (update frequency in seconds)

        // Update timer display
        timerText.text = String.format("Timer: %.2f", elapsed_time);

        // Check if time is up (e.g., after 30 seconds)
        if (elapsed_time >= max_game_time) {
          timer = false; // Stop the timer
          deleteObjScreen3();
          currentPlayer = newGame(); // Reset the game for the next player
          continue; // Skip the rest of the loop
        }
      }

      // End of session logic
      if (current_game >= games_per_session) {

        deleteObjScreen4();
        addObjsScreen4();

        // Save player data to file
        currentPlayer.saveToFile(fileName);

        // Reset for next session
        current_game = 0; // Reset game count
        currentPlayer = newGame(); // Start a new game
      }

      // Das Spielfeld neu zeichnen
      spielfeld.zeichnen();

      // Etwas warten
      spielfeld.warten(update_frequency);
    }
  }

  private static void startTimer() {
    elapsed_time = 0.0f; // Reset elapsed time
  }

  private static Player newGame() {

    addObjsScreen1();

    return new Player(possibleNames[(int) (Math.random() * possibleNames.length)]);
  }

  private static void deleteObjScreen1() {

    // Start with game screen 1
    spielfeld.entfernen(agePlus);
    spielfeld.entfernen(ageMinus);
    spielfeld.entfernen(ageText);
    spielfeld.entfernen(genderText);
    spielfeld.entfernen(genderF);
    spielfeld.entfernen(genderM);
    spielfeld.entfernen(genderD);
    spielfeld.entfernen(medicalTrainingCheckBox);
    spielfeld.entfernen(medicalTrainingText);
    spielfeld.entfernen(buttonStart);
  }

  private static void deleteObjScreen2() {
    spielfeld.entfernen(textDescription);
    spielfeld.entfernen(arrowRight);
    spielfeld.entfernen(arrowLeft);
    spielfeld.entfernen(image);
    spielfeld.entfernen(buttonNext);
  }

  private static void deleteObjScreen3() {
    spielfeld.entfernen(textFrage);
    spielfeld.entfernen(imageSegmented);
    spielfeld.entfernen(timerText);
    spielfeld.entfernen(buttonNein);
    spielfeld.entfernen(buttonJa);
  }

  private static void deleteObjScreen4() {
    spielfeld.entfernen(dankeText);
  }

  private static void addObjsScreen1() {
    spielfeld.hinzufügen(agePlus);
    spielfeld.hinzufügen(ageMinus);
    spielfeld.hinzufügen(ageText);
    spielfeld.hinzufügen(genderText);
    spielfeld.hinzufügen(genderF);
    spielfeld.hinzufügen(genderM);
    spielfeld.hinzufügen(genderD);
    spielfeld.hinzufügen(medicalTrainingCheckBox);
    spielfeld.hinzufügen(medicalTrainingText);
    spielfeld.hinzufügen(buttonStart);
  }

  private static void addObjsScreen2() {
    spielfeld.hinzufügen(textDescription);
    spielfeld.hinzufügen(arrowRight);
    spielfeld.hinzufügen(arrowLeft);
    spielfeld.hinzufügen(image);
    spielfeld.hinzufügen(buttonNext);
  }

  private static void addObjsScreen3() {
    spielfeld.hinzufügen(textFrage);
    spielfeld.hinzufügen(imageSegmented);
    spielfeld.hinzufügen(timerText);
    spielfeld.hinzufügen(buttonNein);
    spielfeld.hinzufügen(buttonJa);
  }

  private static void addObjsScreen4() {
    spielfeld.hinzufügen(dankeText);
  }

  private static void loadImagesAndMasks() {

    java.io.File imageFolder = new java.io.File("src/wima2025_exhibit/images");

    if (imageFolder.exists() && imageFolder.isDirectory()) {
      for (java.io.File file : imageFolder.listFiles()) {
        if (file.isFile() && (file.getName().endsWith(image_format))) {
          availableImages.add("images/" + file.getName());
        }
      }
    }

    // What are the available images and masks?
    System.out.println("Available images: " + availableImages);

    // If there is a problem with finding the images dont start
    if (availableImages.isEmpty()) {
      throw new IllegalStateException("Images are not available.");
    }
  }

  // To check if the mask is correct, now the logic works with images names you
  // gave me
  private static boolean isMaskCorrect(String maskName) {
    // Check if mask contains any of the incorrect options
    for (String option : availableMasksOptions) {
      if (maskName.contains(option)) {
        return false; // Contains incorrect option, so mask is not correct
      }
    }
    return true; // Doesn't contain any incorrect options, so mask is correct
  }

  private static void setRandomImageAndMask() {

    // Get random image
    String selectedImage = availableImages.get((int) (Math.random() * availableImages.size()));

    // Combine image name with mask suffix to get mask
    String imageBaseName = selectedImage.substring(selectedImage.lastIndexOf('/') + 1, selectedImage.lastIndexOf('.'));
    String selectedMask = "masks/" + imageBaseName
        + "_" + availableMasksTypes[(int) (Math.random() * availableMasksTypes.length)]
        + "_" + availableMasksOptions[(int) (Math.random() * availableMasksOptions.length)]
        + image_format;

    System.out.println("Selected image: " + selectedImage);
    System.out.println("Selected mask: " + selectedMask);

    if (!java.nio.file.Files.exists(java.nio.file.Paths.get("src/wima2025_exhibit/masks/" + selectedMask))) {
      throw new IllegalStateException("A mask is not available: " + selectedMask);
    }
    // Set the images
    image.bildname = selectedImage;
    imageSegmented.bildname = selectedMask;
  }

  // logic to implement
  private static double computeScore(boolean correct) {
    if (correct) {
      return 1.0; // Correct answer gives full score
    } else {
      return 0.0; // Incorrect answer gives no score
    }
  }

  private static boolean isSpielobjektBeiMaus(Spielobjekt spielobjekt) {

    // Is the spielobjekt at the mouse position?
    return spielfeld.spielobjektBeiMaus == spielobjekt;

  }

}

/*
 * idea per progetto
 * - it works continuously, there is a start screen that shows "start" button in
 * the middle of the screen.
 * startButton
 * 
 * - when button pressed, assigns a random id to the session. start showing
 * random images with random mask
 * spielobjekt
 * textFrage
 * bild
 * maske
 * text
 * buttonNein
 * buttonJa
 * other
 * list availableImages
 * list availableMasks
 * 
 * - saves the session id, image id, mask id, and the answer (yes/no) in a json
 * file
 * jsonObject (list?)
 * 
 * Example JSON entry for the project idea:
 * {
 * "sessionId": "abc123",
 * "entries": [
 * {
 * "imageId": "image1.png",
 * "maskId": "mask1.png",
 * "answer": "yes",
 * "rightAnswer": "yes"
 * },
 * {
 * "imageId": "image2.png",
 * "maskId": "mask2.png",
 * "answer": "no",
 * "rightAnswer": "yes"
 * }
 * ]
 * }
 * 
 * domande:
 * - come installo le dependencies in questo progetto? uso classpath?
 */
