package wima2025_exhibit;

import java.awt.Color;
import java.util.List;
import java.util.ArrayList;

class GameRecord {
  /**
   * Represents a record of a game played by a player.
   * Contains information about the image, mask, whether the guess was correct,
   * and the score.
   */

  public String image;
  public String mask;
  public boolean correctlyGuessed;
  double score;

  public GameRecord(String image, String mask, boolean correctlyGuessed, double score) {
    this.image = image;
    this.mask = mask;
    this.correctlyGuessed = correctlyGuessed;
    this.score = score;
  }

  @Override
  public String toString() {
    return image + "," + mask + "," + correctlyGuessed + "," + score;
  }
}

class Player {
  /**
   * Represents a player
   * Stores player age_group, name, gender, score, medical training, a list of
   * GameHistory objects
   * and the method to save the data to a file.
   */
  private int age_group;
  public String name;
  public String gender;
  public double score;
  public boolean medical_training;
  public List<GameRecord> gameHistory = new java.util.ArrayList<>();

  public Player(String name) {
    this.age_group = 1;
    this.gender = "unknown";
    this.name = name;
    this.score = 0;
    this.medical_training = false;
  }

  public void addGameRecord(String image, String mask, boolean correctlyGuessed, double score) {
    gameHistory.add(new GameRecord(image, mask, correctlyGuessed, score));
  }

  public void saveToFile(String filename) {
    System.out.println("Saving player data to " + filename);
    try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(filename, true))) {

      // Write player info once
      writer.println("Player," + name + "," + gender + "," + age_group + "," + medical_training + "," + score);

      // Write each game record
      for (GameRecord record : gameHistory) {
        writer.println("Game," + record);
      }

      writer.println();
    } catch (java.io.IOException e) {
      System.err.println("Error saving player data: " + e.getMessage());
    }
  }

  public void increaseAge() {
    if (age_group < 99) {
      age_group++;
    }
  }

  public void decreaseAge() {
    if (age_group > 1) {
      age_group++;
    }
  }

  public String generateAgeText() {
    // return "Wie alt Sind Sie " + age_group * 1 + " - " + (age_group + 1) * 1 + " Jahre";
    if (age_group == 99) {
      return "Wie alt Sind Sie? 99+ Jahre";
    }
    return "Wie alt Sind Sie? " + age_group + " Jahre";
  }
}

public class Main {
  /**
   * Einstiegspunkt des Programms.
   * 
   * @param args Kommandozeilenparameter
   */

  // Constants
  public static final double max_game_time = 30.0; // Maximum game time in seconds
  public static final String fileName = "game1.txt"; // File name for saving game data
  public static final int repetitions_per_session = 2; // Number of games per player
  public static final int update_frequency = 50; // How often to update the game state in milliseconds

  // Possible names.. to add
  // 10 scientists/personalities (gender balanced, some related to Mainz)
  public static final String[] possibleNames = {
    "Gutenberg",    // Johannes Gutenberg (Mainz)
    "Curie",        // Marie Curie (female)
    "Einstein",     // Albert Einstein
    "Hopper",       // Grace Hopper (female)
    "Noether",      // Emmy Noether (female, mathematician)
    "Lavoisier",    // Antoine Lavoisier
    "Kästner",      // Erich Kästner (gender neutral)
    "Boehringer",   // Albert Boehringer
    "Schott",       // Otto Schott
    "Meitner",      // Lise Meitner (female physicist)
    "Goeppert",     // Maria Goeppert Mayer (female physicist)
    "Franklin",     // Rosalind Franklin (female scientist)
    "Lovelace"      // Ada Lovelace (female mathematician)
  };

  // 10 adjectives (gender neutral, positive)
  public static final String[] possibleAdjectives = {
    "klug",         // smart
    "schnell",      // fast
    "kreativ",      // creative
    "mutig",        // brave
    "freundlich",   // friendly
    "neugierig",    // curious
    "geduldig",     // patient
    "witzig",       // witty
    "fleißig",      // diligent
    "ruhig"         // calm
  };

  // Define spielfeld
  public static final Spielfeld spielfeld = new Spielfeld();

  // Images and masks list
  public static final List<String> availableImages = new ArrayList<>();
  public static final String[] availableMasksTypes = { "_Overlay", "_Outline" };
  public static final String[] availableMasksOptions = { "_Oversized", "_Wrong_mask", "_Undersized", "" }; // Empty string for correct mask
  
  // image format
  public static final String image_format = ".png";

  // Constants for layout
  public static final int screen_center_x = 700;
  public static final int button_width = 200;
  public static final int button_height = 100;
  public static final int start_y = 200;
  public static final int vertical_spacing = 150;
  public static final int checkbox_size = 50;
  public static final int image_width = 113; // This can be adjusted based on the actual image size
  public static final int image_height = 202;

  public static final int start_x = screen_center_x - 400;
  public static final int end_x = screen_center_x + 400;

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

  // Screen tracker
  public static int current_screen = 0;

  public static void main(String[] args) {

    // Screen1 objects
    // Spielobjekt agePlus = new Spielobjekt();
    agePlus.bildname = "graphics/button_plus.png";
    agePlus.breite = checkbox_size;
    agePlus.höhe = checkbox_size;

    // Spielobjekt ageMinus = new Spielobjekt();
    ageMinus.bildname = "graphics/button_minus.png";
    ageMinus.breite = checkbox_size;
    ageMinus.höhe = checkbox_size;

    // Spielobjekt ageText = new Spielobjekt();
    ageText.text = "Wie alt sind Sie? 0 - 5 Jahre";
    ageText.textgrosse = 30f;
    ageText.breite = 400;
    ageText.höhe = 50;

    // Spielobjekt genderText = new Spielobjekt();
    genderText.text = "Wie ist Ihr Geschlecht?";
    genderText.textgrosse = 30f;
    genderText.breite = 400;
    genderText.höhe = 50;

    // Spielobjekt genderF = new Spielobjekt();
    genderF.bildname = "graphics/button_female_unselected.png";
    // genderF.text = "Weiblich";
    genderF.breite = button_width;
    genderF.höhe = button_height;

    // Spielobjekt genderM = new Spielobjekt();
    genderM.bildname = "graphics/button_male_unselected.png";
    // genderM.text = "Männlich";
    genderM.breite = button_width;
    genderM.höhe = button_height;

    // Spielobjekt genderD = new Spielobjekt();
    genderD.bildname = "graphics/button_divers_unselected.png";
    // genderD.text = "Divers";
    genderD.breite = button_width;
    genderD.höhe = button_height;

    // Spielobjekt medicalTrainingCheckBoxFalse = new Spielobjekt();
    medicalTrainingCheckBox.bildname = "graphics/checkbox_unchecked.png";
    medicalTrainingCheckBox.breite = checkbox_size;
    medicalTrainingCheckBox.höhe = checkbox_size;

    // Spielobjekt medicalTrainingText = new Spielobjekt();
    medicalTrainingText.text = "Haben Sie eine medizinische Ausbildung?";
    medicalTrainingText.textgrosse = 30f;
    medicalTrainingText.breite = checkbox_size;
    medicalTrainingText.höhe = checkbox_size;

    // Spielobjekt buttonStart = new Spielobjekt();
    buttonStart.bildname = "graphics/button_start.png";
    buttonStart.breite = button_width;
    buttonStart.höhe = button_height;

    // Screen 1 positions
    // Age Text
    ageText.positionX = start_x;
    ageText.positionY = start_y + 1 * vertical_spacing;

    // Age Minus Button 
    ageMinus.positionX = end_x - checkbox_size - 100;
    ageMinus.positionY = start_y + 1 * vertical_spacing;

    // Age Plus Button
    agePlus.positionX = end_x - checkbox_size;
    agePlus.positionY = start_y + 1 * vertical_spacing;

    // Gender Text
    genderText.positionX = start_x;
    genderText.positionY = start_y + 2 * vertical_spacing;

    // Gender Buttons
    genderF.positionX = end_x - 40 - 3 * button_width;
    genderF.positionY = start_y + 2 * vertical_spacing;

    genderM.positionX = end_x - 20 - 2 * button_width;
    genderM.positionY = start_y + 2 * vertical_spacing;

    genderD.positionX = end_x - button_width;
    genderD.positionY = start_y + 2 * vertical_spacing;

    // Medical Training Text
    medicalTrainingText.positionX = start_x;
    medicalTrainingText.positionY = start_y + 3 * vertical_spacing;

    // Checkbox
    medicalTrainingCheckBox.positionX = end_x - checkbox_size;
    medicalTrainingCheckBox.positionY = start_y + 3 * vertical_spacing;

    // Start Button
    buttonStart.positionX = screen_center_x;
    buttonStart.positionY = start_y + 4 * vertical_spacing;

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
    image.breite = image_width;
    image.höhe = image_height;

    // Spielobjekt buttonNext = new Spielobjekt();
    buttonNext.bildname = "graphics/button_next.png";
    buttonNext.breite = button_width;
    buttonNext.höhe = button_height;

    // Positioning for Screen 2
    // Image on the left side
    image.positionX = screen_center_x - image_width; // Padding from left edge
    image.positionY = start_y + 100; // Adjust for centering

    // Arrows at top-left and top-right of the image
    arrowLeft.positionX = image.positionX - arrowLeft.breite - 10; // 40 - 50 - 10 = -20 (adjust if needed)
    arrowLeft.positionY = image.positionY;

    arrowRight.positionX = image.positionX + image.breite + 10; // 40 + 750 + 10 = 800
    arrowRight.positionY = image.positionY;

    // Text to the right of the image
    textDescription.positionX = arrowRight.positionX + 200; // 800 + 10 = 810
    textDescription.positionY = start_y + 50; // Align with image top

    // Reduce width to fit within screen
    textDescription.breite = 250; // max safe width: 1080 - 810 = 270

    // Next button 
    buttonNext.positionX = screen_center_x; // 540 - 100 = 440
    buttonNext.positionY = start_y + 4 * vertical_spacing;

    // Screen 3
    // Spielobjekt textFrage = new Spielobjekt();
    textFrage.text = "Identifiziert diese Maske die gewünschten \nBereiche des MRT-Bildes genau?";
    textFrage.textgrosse = 20f;
    textFrage.textfarbe = Color.BLACK;
    textFrage.positionX = 1000;
    textFrage.positionY = 300;

    // Spielobjekt imageSegmented = new Spielobjekt();
    imageSegmented.bildname = "Test.png";
    imageSegmented.breite = image_width;
    imageSegmented.höhe = image_height;

    // Spielobjekt timer = new Spielobjekt();
    timerText.text = "Timer";
    timerText.textgrosse = 20f;
    timerText.breite = 200;
    timerText.höhe = 50;

    // Spielobjekt buttonNein = new Spielobjekt();
    buttonNein.bildname = "graphics/button_nein.png";
    buttonNein.breite = button_width;
    buttonNein.höhe = button_height;

    // Spielobjekt buttonJa = new Spielobjekt();
    buttonJa.bildname = "graphics/button_ja.png";
    buttonJa.breite = button_width;
    buttonJa.höhe = button_height;

    // Positioning for Screen 3
    // Timer
    timerText.positionX = 800 - timerText.breite - 20; // Right-aligned with 20px margin
    timerText.positionY = start_y;

    // Image on the left side
    imageSegmented.positionX = 40; // Padding from left
    imageSegmented.positionY = 300; // Adjust for centering

    // Text to the right of the image
    textFrage.positionX = imageSegmented.positionX + imageSegmented.breite + 20; // 40 + 750 + 20 = 810
    textFrage.positionY = imageSegmented.positionY;
    textFrage.breite = 250;
    textFrage.höhe = 100;

    // Buttons below the text
    buttonNein.positionX = textFrage.positionX; // Align left with text
    buttonNein.positionY = textFrage.positionY + textFrage.höhe + 40; // Space below text

    buttonJa.positionX = buttonNein.positionX + buttonNein.breite + 20; // Next to Nein
    buttonJa.positionY = buttonNein.positionY;

    // Screen 4
    dankeText.text = "Danke für deine Teilnahme!\nDrücke den linken Pfeil für ein neues Spiel.";
    dankeText.positionX = screen_center_x - 200;
    dankeText.positionY = 500;

    // Setup the game
    loadImagesAndMasks();
    Player currentPlayer = newGame();
    boolean timer = false;
    int current_repetition = 0; // Placeholder for current game number

    spielfeld.zeichnen(); // call the Zeichen function
    boolean already_pressed = false; // To track if the mouse was already pressed to avoid multiple clicks

    // Hauptschleife
    while (true) {

      // Secret button to start a new game
      if (spielfeld.linksGedrückt) {
        currentPlayer = newGame();
        current_repetition = 0;
      }

      // WHen the mouse is clicked
      if (spielfeld.linksGeklickt && !already_pressed) {

        // Set to true to avoid multiple clicks
        already_pressed = true;

        // Screen 1
        // Select and show age
        if (isSpielobjektBeiMaus(agePlus)) {
          currentPlayer.increaseAge();
          ageText.text = currentPlayer.generateAgeText();
        }
        if (isSpielobjektBeiMaus(ageMinus)) {
          currentPlayer.decreaseAge();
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
          if (!(currentPlayer.gender.equals("unknown"))) {

            setScreen(2);
            setRandomImageAndMask(); // Set a random image and mask for the game

          }

        }

        // Logic for screen 2
        if (isSpielobjektBeiMaus(buttonNext)) {
          setScreen(3);

          // Start timer
          startTimer();
          timer = true;
        }

        // Logic for screen 3
        if (isSpielobjektBeiMaus(buttonJa)) {
          setScreen(2);
          timer = false;
          current_repetition++;

          currentPlayer.score += computeScore(isMaskCorrect(imageSegmented.bildname)); // Increment score if the mask is

          // Add game record with the current image and maskÍ
          currentPlayer.addGameRecord(image.bildname, imageSegmented.bildname, isMaskCorrect(imageSegmented.bildname),
              computeScore(!isMaskCorrect(imageSegmented.bildname)));

          setRandomImageAndMask();
        }

        if (isSpielobjektBeiMaus(buttonNein)) {
          setScreen(2);
          timer = false;
          current_repetition++;

          currentPlayer.score += computeScore(!isMaskCorrect(imageSegmented.bildname)); // Increment score if the mask
                                                                                        // is not correct

          // Add game record with the current image and mask
          currentPlayer.addGameRecord(image.bildname, imageSegmented.bildname, !isMaskCorrect(imageSegmented.bildname),
              computeScore(!isMaskCorrect(imageSegmented.bildname)));

          setRandomImageAndMask();
        }
      } else {

        // Reset the pressed flag if the mouse is released
        already_pressed = false;
      }

      // Logic for timer
      if (timer == true) {
        // Update elapsed time
        elapsed_time += update_frequency / 1000f; // Update the loop time (update frequency in seconds)

        // Update timer display
        timerText.text = String.format("Timer: %.1f", max_game_time - elapsed_time);

        // Check if time is up (e.g., after 30 seconds)
        if (elapsed_time >= max_game_time) {
          timer = false; // Stop the timer
          currentPlayer = newGame(); // Reset the game for the next player
          continue; // Skip the rest of the loop
        }
      }

      // End of session logic
      if (current_repetition >= repetitions_per_session) {

        setScreen(4);
        current_repetition = 0; // Reset game count for the next session

        // Save player data to file
        currentPlayer.saveToFile(fileName);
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

    Player player = new Player(possibleAdjectives[(int) (Math.random() * possibleAdjectives.length)] + possibleNames[(int) (Math.random() * possibleNames.length)]);
    // Reset the screen 1 information
    ageText.text = player.generateAgeText();
    genderF.bildname = "graphics/button_female_unselected.png";
    genderM.bildname = "graphics/button_male_unselected.png";
    genderD.bildname = "graphics/button_divers_unselected.png";
    medicalTrainingCheckBox.bildname = "graphics/checkbox_unchecked.png";

    // Set screen to 1
    setScreen(1);

    return player;
  }

  private static void setScreen(int target_screen) {

    // Remove objects from the current screen
    switch (current_screen) {
      case 1:
        deleteObjScreen1();
        break;
      case 2:
        deleteObjScreen2();
        break;
      case 3:
        deleteObjScreen3();
        break;
      case 4:
        deleteObjScreen4();
        break;
    }

    // Add objects for the target screen
    switch (target_screen) {
      case 1:
        addObjsScreen1();
        break;
      case 2:
        addObjsScreen2();
        break;
      case 3:
        addObjsScreen3();
        break;
      case 4:
        addObjsScreen4();
        break;
    }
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

    current_screen = 1; // Update current screen to 1
  }

  private static void addObjsScreen2() {
    spielfeld.hinzufügen(textDescription);
    spielfeld.hinzufügen(arrowRight);
    spielfeld.hinzufügen(arrowLeft);
    spielfeld.hinzufügen(image);
    spielfeld.hinzufügen(buttonNext);

    current_screen = 2; // Update current screen to 2

  }

  private static void addObjsScreen3() {
    spielfeld.hinzufügen(textFrage);
    spielfeld.hinzufügen(imageSegmented);
    spielfeld.hinzufügen(timerText);
    spielfeld.hinzufügen(buttonNein);
    spielfeld.hinzufügen(buttonJa);

    current_screen = 3; // Update current screen to 3
  }

  private static void addObjsScreen4() {
    spielfeld.hinzufügen(dankeText);

    current_screen = 4; // Update current screen to 4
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
        + availableMasksTypes[(int) (Math.random() * availableMasksTypes.length)]
        + availableMasksOptions[(int) (Math.random() * availableMasksOptions.length)]
        + image_format;

    System.out.println("Selected image: " + selectedImage);
    System.out.println("Selected mask: " + selectedMask);

    // Check if the image exists
    if (!java.nio.file.Files.exists(java.nio.file.Paths.get("src/wima2025_exhibit/" + selectedMask))) {
      throw new IllegalStateException("A mask is not available: src/wima2025_exhibit/" + selectedMask);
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
