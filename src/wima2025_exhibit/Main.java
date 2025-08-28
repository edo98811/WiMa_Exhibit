package wima2025_exhibit;

import java.util.*;
import java.awt.Dimension;
import java.awt.Toolkit;
/*
* Important notes about the program: 
* the info on how the csv should be structured are in the class related to each object that then is saved (Round, Player)
* The info on how the csv should be structured for the images is in the ImageManager class
* The relative paths are relative to the source foler of the project:  src/wima2025_exhibit/images
 */

class UniqueNameGenerator {
  /*
   * Generates unique names by combining adjectives and names.
   * The combinations are shuffled to ensure randomness.
   * A new combination can be retrieved using getUniqueName().
   * When all combinations are used, an exception is thrown.
   */
  private final List<String> allCombinations;
  private int currentIndex = 0;

  public UniqueNameGenerator(String[] adjectives, String[] names) {
    // Generate all combinations
    List<String> combinations = new ArrayList<>();
    for (String adj : adjectives) {
      for (String name : names) {
        combinations.add(adj + name);
      }
    }

    // Shuffle to randomize
    Collections.shuffle(combinations);

    // Store as iterator
    this.allCombinations = combinations;
  }

  public String getUniqueName() {
    if (currentIndex < allCombinations.size()) {
      return allCombinations.get(currentIndex++);
    } else {
      throw new RuntimeException("No more unique names available!");
    }
  }
}

/*
 * Main class to run the game.
 * It initializes the game, sets up the screens, and handles user input.
 * The first section sets up the game objects and their positions. The positions
 * are relative to the screen dimension
 * The second section contains the main game loop, which handles user input,
 */

public class Main {
  /**
   * Einstiegspunkt des Programms.
   * 
   * @param args Kommandozeilenparameter
   */

  // Constants
  public static final int repetitions_per_session = 20; // Number of games per session
  public static final int update_frequency = 40; // How often to update the game state in milliseconds
  public static final int sessionIdentifier = 1;

  // Define spielfeld
  public static final Spielfeld spielfeld = new Spielfeld();

  // Possible names.. to add
  // 20 scientists/personalities (gender balanced, some related to Mainz)
  public static final String[] possibleNames = {
      "Gutenberg", // Johannes Gutenberg (Mainz)
      "Curie", // Marie Curie (female)
      "Einstein", // Albert Einstein
      "Hopper", // Grace Hopper (female)
      "Noether", // Emmy Noether (female, mathematician)
      "Lavoisier", // Antoine Lavoisier
      "Kästnerb", // Erich Kästner (gender neutral)
      "Boehringer", // Albert Boehringer
      "Schott", // Otto Schott
      "Meitner", // Lise Meitner (female physicist)
      "Goeppert", // Maria Goeppert Mayer (female physicist)
      "Franklin", // Rosalind Franklin (female scientist)
      "Lovelace", // Ada Lovelace (female mathematician),
      "Planck", // Max Planck (physicist, German)
      "Hahn", // Otto Hahn (chemist, German)
      "Hilbert", // David Hilbert (mathematician, German)
      "Fleming", // Alexander Fleming (discoverer of penicillin)
      "Turing", // Alan Turing (computer scientist)
      "Gauss", // Carl Friedrich Gauss (mathematician)
      "Tesla", // Nikola Tesla (inventor, engineer)
      "Bose", // Satyendra Nath Bose (physicist)
      "Goodall", // Jane Goodall (female primatologist)
      "Carson" // Rachel Carson (female environmentalist)
  };

  // 40 adjectives (gender neutral, positive)
  public static final String[] possibleAdjectives = {
      "Smart",
      "Fast",
      "Creative",
      "Brave",
      "Friendly",
      "Curious",
      "Patient",
      "Witty",
      "Diligent",
      "Calm",
      "Kind",
      "Honest",
      "Loyal",
      "Generous",
      "Energetic",
      "Confident",
      "Ambitious",
      "Polite",
      "Reliable",
      "Thoughtful",
      "Optimistic",
      "Charming",
      "Humble",
      "Adventurous",
      "Cheerful",
      "Strong",
      "Gentle",
      "Determined",
      "Independent",
      "Bold",
      "Sincere",
      "Compassionate",
      "Respectful",
      "Playful",
      "Gracious",
      "Warmhearted",
      "Tactful",
      "Open-minded",
      "Clever",
      "Balanced"
  };
  private static final UniqueNameGenerator nameGenerator = new UniqueNameGenerator(possibleAdjectives, possibleNames);

  // // Game objects
  public static final Spielobjekt restartButton = new Spielobjekt();

  // Restart button
  // Screen 1
  public static final Spielobjekt nameText = new Spielobjekt();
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
  public static float elapsed_time = 0.0f; // Placeholder for elapsed time

  // Screen tracker
  public static int current_screen = 0;

  public static final ImageManager imageManager = new ImageManager();

  public static void main(String[] args) {

    // Get screen size for adaptive layout
    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    final int screen_width = (int) screenSize.getWidth();
    final int screen_height = (int) screenSize.getHeight();

    // Constants for layout
    final int screen_center_x = screen_width / 2;
    final int vertical_spacing = screen_height / 7;
    final int start_y = screen_height / 6;

    final int button_width = 200;
    final int button_height = 100;
    final int checkbox_size = 50;

    final int image_height = 700;
    final int image_width = 500;

    final int start_x = screen_center_x - 500;
    final int end_x = screen_center_x + 500;

    // Position restart button and name text (common to all screens)
    restartButton.positionX = screen_width - 450;
    restartButton.positionY = screen_height - 110;
    restartButton.breite = 400;
    restartButton.höhe = 50;

    // Spielobjekt ageText = new Spielobjekt();
    nameText.text = "";
    nameText.textgrosse = 20f;
    nameText.positionX = screen_width - 750;
    nameText.positionY = screen_height - 50;

    // Restart button
    restartButton.bildname = "graphics/button_erneut_starten.png";
    restartButton.breite = 400;
    restartButton.höhe = 100;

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
    ageText.text = "Wie alt sind Sie? 25 Jahre";
    ageText.textgrosse = 30f;

    // Spielobjekt genderText = new Spielobjekt();
    genderText.text = "Wie ist Ihr Geschlecht?";
    genderText.textgrosse = 30f;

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
    // genderD.bildname = "graphics/button_divers_unselected.png";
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
    // Name Text
    // nameText.positionX = start_x + 250;
    // nameText.positionY = start_y;
    // nameText.textfarbe = Color.RED;

    // Age Text
    ageText.positionX = start_x;
    ageText.positionY = start_y + 1 * vertical_spacing;

    // Age Minus Button
    ageMinus.positionX = end_x - checkbox_size - 100;
    ageMinus.positionY = start_y + 1 * vertical_spacing - checkbox_size / 2 - 15;

    // Age Plus Button
    agePlus.positionX = end_x - checkbox_size;
    agePlus.positionY = start_y + 1 * vertical_spacing - checkbox_size / 2 - 15;

    // Gender Text
    genderText.positionX = start_x;
    genderText.positionY = start_y + 2 * vertical_spacing;

    // Gender Buttons
    genderF.positionX = end_x - 40 - 3 * button_width;
    genderF.positionY = start_y + 2 * vertical_spacing - button_height / 2 - 15;

    genderM.positionX = end_x - 20 - 2 * button_width;
    genderM.positionY = start_y + 2 * vertical_spacing - button_height / 2 - 15;

    genderD.positionX = end_x - button_width;
    genderD.positionY = start_y + 2 * vertical_spacing - button_height / 2 - 15;

    // Medical Training Text
    medicalTrainingText.positionX = start_x;
    medicalTrainingText.positionY = start_y + 3 * vertical_spacing;

    // Checkbox
    medicalTrainingCheckBox.positionX = end_x - checkbox_size;
    medicalTrainingCheckBox.positionY = start_y + 3 * vertical_spacing - checkbox_size / 2 - 15;

    // Start Button
    buttonStart.positionX = screen_center_x - button_width / 2;
    buttonStart.positionY = start_y + 4 * vertical_spacing;

    // Screen 2
    // Spielobjekt textDescription = new Spielobjekt();
    textDescription.text = "Der Pfeil zeigt auf ein Organ im MRT-Bild.\nEntscheide für dieses eine Organ, \nob die gezeigte Maske die Grenzen \ndes Organs präzise und vollständig abbildet. ";
    textDescription.textgrosse = 25f;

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
    image.positionX = screen_center_x - image_width - 40; // Center the image on the left side
    image.positionY = start_y;

    // Arrows at top-left and top-right of the image
    arrowLeft.positionX = image.positionX; // 40 - 50 - 10 = -20 (adjust if needed)
    arrowLeft.positionY = image.positionY - 20 - arrowLeft.höhe / 2;

    arrowRight.positionX = image.positionX + image_width - arrowRight.breite;
    arrowRight.positionY = image.positionY - 20 - arrowRight.höhe / 2;

    // Text to the right of the image
    textDescription.positionX = screen_center_x + 40;
    textDescription.positionY = start_y + vertical_spacing;

    // Next button
    buttonNext.positionX = textDescription.positionX;
    buttonNext.positionY = textDescription.positionY + textDescription.höhe + 200;

    // Screen 3
    // Spielobjekt textFrage = new Spielobjekt();
    textFrage.text = "Identifiziert diese Maske die gewünschten \nBereiche des MRT-Bildes genau?";
    textFrage.textgrosse = 25f;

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

    textFrage.breite = 250;
    textFrage.höhe = 70;

    // Positioning for Screen 3
    // Timer
    timerText.positionX = end_x - timerText.breite;
    timerText.positionY = start_y;

    imageSegmented.positionX = screen_center_x - image_width - 40; // Center the image on the left side
    imageSegmented.positionY = start_y;

    // Text to the right of the image
    textFrage.positionX = screen_center_x + 40;
    textFrage.positionY = start_y + vertical_spacing; // To avoid having the button directly after the start button
                                                      // and risk double click

    // Buttons below the text
    buttonNein.positionX = textFrage.positionX; // Align left with text
    buttonNein.positionY = textFrage.positionY + textFrage.höhe + 20; // Space below text

    buttonJa.positionX = buttonNein.positionX + buttonNein.breite + 20; // Next to Nein
    buttonJa.positionY = buttonNein.positionY;

    // Screen 4
    dankeText.text = "Danke für Ihre Teilnahme!";
    dankeText.positionX = start_x;
    dankeText.positionY = start_y + 2 * vertical_spacing;

    imageManager.readImages(); // Load images from CSV file
    newGame();
    PlayerRecord currentPlayer = new PlayerRecord(nameGenerator.getUniqueName()); // Create a new player with a unique
                                                                                  // name
    nameText.text = "Ihr Name ist: " + currentPlayer.getName();

    int currentMaskId = 0; // Placeholder for current mask id
    boolean timer = false;
    int current_repetition = 0; // Placeholder for current game number
    boolean already_pressed = false; // To track if the mouse was already pressed to avoid multiple clicks

    // Save an empty round (to create file for scoring app)
    new RoundRecord(
        0,
        false,
        true,
        10f,
        0,
        "NullPlayer").saveToCSV();

    spielfeld.zeichnen(); // call the Zeichen function

    // Hauptschleife
    while (true) {

      // Conditions that make the game restart
      // It restarts when the left mouse button is pressed or when the elapsed time
      // exceeds the maximum time and the timer is running
      if (spielfeld.linksGedrückt || (elapsed_time >= RoundRecord.getMaxTime() && timer)
          || (isSpielobjektBeiMaus(restartButton) && spielfeld.linksGeklickt)) {

        timer = false; // Stop the timer if time is up
        newGame();
        currentPlayer = new PlayerRecord(nameGenerator.getUniqueName());
        nameText.text = "Ihr Name ist: " + currentPlayer.getName();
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
          currentPlayer.setGender("D");

          genderF.bildname = "graphics/button_female_unselected.png";
          genderM.bildname = "graphics/button_male_unselected.png";
          genderD.bildname = "graphics/button_divers_selected.png";
        }
        if (isSpielobjektBeiMaus(genderM)) {
          currentPlayer.setGender("M");

          genderF.bildname = "graphics/button_female_unselected.png";
          genderD.bildname = "graphics/button_divers_unselected.png";
          genderM.bildname = "graphics/button_male_selected.png";
        }
        if (isSpielobjektBeiMaus(genderF)) {
          currentPlayer.setGender("F");

          genderM.bildname = "graphics/button_male_unselected.png";
          genderD.bildname = "graphics/button_divers_unselected.png";
          genderF.bildname = "graphics/button_female_selected.png";
        }

        // Training in medicine
        if (isSpielobjektBeiMaus(medicalTrainingCheckBox)) {

          if (currentPlayer.getMedicalTraining() == false) {
            medicalTrainingCheckBox.bildname = "graphics/checkbox_checked.png";
            currentPlayer.setMedicalTraining(true);
          } else {
            medicalTrainingCheckBox.bildname = "graphics/checkbox_unchecked.png";
            currentPlayer.setMedicalTraining(false);
          }
        }

        // Start the game
        if (isSpielobjektBeiMaus(buttonStart)) {
          if (!Objects.equals(currentPlayer.getGender(), "")) {

            // Print player info to console
            System.out.println("Starting game with player: " + currentPlayer.getGender() + " " + currentPlayer.getName()
                + ", Age: " + currentPlayer.generateAgeText() + ", Medical Training: "
                + currentPlayer.getMedicalTraining());

            // We save all the info on all the players that start(we collect all the data),
            // later we can filter based on who actually finished the game
            currentPlayer.saveToCSV();

            setScreen(2);
            currentMaskId = getRandomMask(); // Get a new random image id
          }

        }

        // Logic for screen 2
        if (isSpielobjektBeiMaus(buttonNext)) {
          setScreen(3);

          // Start timer
          elapsed_time = 0.0f;
          timer = true;
        }

        // Logic for screen 3
        // Handle the guess in each round
        if (isSpielobjektBeiMaus(buttonJa) || isSpielobjektBeiMaus(buttonNein)) {

          setScreen(2);
          timer = false;

          // Save the round record
          new RoundRecord(
              currentMaskId,
              isSpielobjektBeiMaus(buttonJa),
              imageManager.isMaskCorrect(currentMaskId),
              elapsed_time,
              currentPlayer.getID(),
              currentPlayer.getName()).saveToCSV();

          // Increment the game count
          current_repetition++;

          // End of game logic
          if (current_repetition >= repetitions_per_session) {

            setScreen(4);
            current_repetition = 0; // Reset game count for the next session
          }

          // Get a new mask for the next round
          currentMaskId = getRandomMask();
        }
      } else {

        // Reset the pressed flag if the mouse is released
        already_pressed = false;
      }

      // Logic for timer
      if (timer == true) {

        elapsed_time += update_frequency / 1000f; // Update the loop time (update frequency in seconds)

        // Update timer display
        timerText.text = String.format("Timer: %.1f", RoundRecord.getMaxTime() - elapsed_time);
      }

      // Das Spielfeld neu zeichnen
      spielfeld.zeichnen();

      // Etwas warten
      spielfeld.warten(update_frequency);
    }
  }

  private static int getRandomMask() {

    // Get a new random image id
    int newMaskId = imageManager.getRandomImage();
    System.out.println("New mask ID: " + newMaskId);

    // Get the paths for the new image and mask
    String maskPath = imageManager.getMaskPath(newMaskId);
    String imagePath = imageManager.getImagePath(newMaskId);
    System.out.println("New mask path: " + maskPath);
    System.out.println("New image path: " + imagePath);

    // Update the images
    imageSegmented.bildname = maskPath;
    image.bildname = imagePath;

    // Return the new mask id
    return newMaskId;
  }

  private static void newGame() {

    // Reset the screen 1 information
    genderF.bildname = "graphics/button_female_unselected.png";
    genderM.bildname = "graphics/button_male_unselected.png";
    genderD.bildname = "graphics/button_divers_unselected.png";
    medicalTrainingCheckBox.bildname = "graphics/checkbox_unchecked.png";

    // Set screen to 1
    setScreen(1);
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

    // Update the current screen tracker
    current_screen = target_screen;
  }

  private static void deleteObjScreen1() {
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
    spielfeld.entfernen(nameText);
    spielfeld.entfernen(restartButton);

    spielfeld.entfernen(textDescription);
    spielfeld.entfernen(arrowRight);
    spielfeld.entfernen(arrowLeft);
    spielfeld.entfernen(image);
    spielfeld.entfernen(buttonNext);
  }

  private static void deleteObjScreen3() {
    spielfeld.entfernen(nameText);
    spielfeld.entfernen(restartButton);

    spielfeld.entfernen(textFrage);
    spielfeld.entfernen(imageSegmented);
    spielfeld.entfernen(timerText);
    spielfeld.entfernen(buttonNein);
    spielfeld.entfernen(buttonJa);
  }

  private static void deleteObjScreen4() {
    spielfeld.entfernen(nameText);
    spielfeld.entfernen(restartButton);

    spielfeld.entfernen(dankeText);
  }

  private static void addObjsScreen1() {
    // spielfeld.hinzufügen(nameText);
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
    spielfeld.hinzufügen(nameText);
    spielfeld.hinzufügen(restartButton);
    spielfeld.hinzufügen(textDescription);
    spielfeld.hinzufügen(arrowRight);
    spielfeld.hinzufügen(arrowLeft);
    spielfeld.hinzufügen(image);
    spielfeld.hinzufügen(buttonNext);
  }

  private static void addObjsScreen3() {
    spielfeld.hinzufügen(nameText);
    spielfeld.hinzufügen(restartButton);
    spielfeld.hinzufügen(textFrage);
    spielfeld.hinzufügen(imageSegmented);
    spielfeld.hinzufügen(timerText);
    spielfeld.hinzufügen(buttonNein);
    spielfeld.hinzufügen(buttonJa);
  }

  private static void addObjsScreen4() {
    spielfeld.hinzufügen(nameText);
    spielfeld.hinzufügen(restartButton);
    spielfeld.hinzufügen(dankeText);
  }

  // Is the spielobjekt at the mouse position?
  private static boolean isSpielobjektBeiMaus(Spielobjekt spielobjekt) {
    return spielfeld.spielobjektBeiMaus == spielobjekt;
  }

}
