package wima2025_exhibit;

import java.awt.Color;
import java.util.*;

class UniqueNameGenerator {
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

public class Main {
  /**
   * Einstiegspunkt des Programms.
   * 
   * @param args Kommandozeilenparameter
   */

  // Constants
  public static final int repetitions_per_session = 2; // Number of games per session
  public static final int update_frequency = 40; // How often to update the game state in milliseconds
  public static final int sessionIdentifier = 1;

  // Define spielfeld
  public static final Spielfeld spielfeld = new Spielfeld();

  // Possible names.. to add
  // 10 scientists/personalities (gender balanced, some related to Mainz)
  public static final String[] possibleNames = {
      "Gutenberg", // Johannes Gutenberg (Mainz)
      "Curie", // Marie Curie (female)
      "Einstein", // Albert Einstein
      "Hopper", // Grace Hopper (female)
      "Noether", // Emmy Noether (female, mathematician)
      "Lavoisier", // Antoine Lavoisier
      "Kästner", // Erich Kästner (gender neutral)
      "Boehringer", // Albert Boehringer
      "Schott", // Otto Schott
      "Meitner", // Lise Meitner (female physicist)
      "Goeppert", // Maria Goeppert Mayer (female physicist)
      "Franklin", // Rosalind Franklin (female scientist)
      "Lovelace" // Ada Lovelace (female mathematician)
  };

  // 10 adjectives (gender neutral, positive)
  public static final String[] possibleAdjectives = {
      "klug", // smart
      "schnell", // fast
      "kreativ", // creative
      "mutig", // brave
      "freundlich", // friendly
      "neugierig", // curious
      "geduldig", // patient
      "witzig", // witty
      "fleißig", // diligent
      "ruhig" // calm
  };
  private static final UniqueNameGenerator nameGenerator = new UniqueNameGenerator(possibleAdjectives, possibleNames);

  // Constants for layout
  public static final int screen_center_x = 720;
  public static final int button_width = 200;
  public static final int button_height = 100;
  public static final int start_y = 200;
  public static final int vertical_spacing = 150;
  public static final int checkbox_size = 50;
  public static final int image_width = 113; // This can be adjusted based on the actual image size
  public static final int image_height = 202;

  public static final int start_x = screen_center_x - 500;
  public static final int end_x = screen_center_x + 500;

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
    nameText.text = "";
    nameText.textgrosse = 30f;

    // Spielobjekt ageText = new Spielobjekt();
    ageText.text = "Wie alt sind Sie? 0 - 5 Jahre";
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
    // Name Text
    nameText.positionX = start_x + 250;
    nameText.positionY = start_y;
    nameText.textfarbe = Color.RED;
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
    textDescription.text = "Task beschreibung...";
    textDescription.textgrosse = 30f;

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
    dankeText.positionX = start_x;
    dankeText.positionY = 500;

    // Setup the game
    ImageManager imageManager = new ImageManager();
    PlayerInfo currentPlayer = newPlayer();  // Create a new player object
    SessionRecord sessionRecord = new SessionRecord(sessionIdentifier);
    HashMap<Long, GameRecord> gameRecords = new HashMap<>(); // Store game records that then will be saved to a csv
    Long gameCount = sessionRecord.getSessionIdentifier(); // Counter for games played
    image.bildname = "images/heart.png"; // Placeholder image
    nameText.text = "Ihr Name ist: " + currentPlayer.getName();

    int currentMaskId = 0; // Placeholder for current mask id
    imageManager.readImages(); // Load images from CSV file

    boolean timer = false;
    int current_repetition = 0; // Placeholder for current game number

    spielfeld.zeichnen(); // call the Zeichen function
    boolean already_pressed = false; // To track if the mouse was already pressed to avoid multiple clicks

    // Hauptschleife
    while (true) {

      // Conditions that make the game restart
      if (spielfeld.linksGedrückt || (elapsed_time >= GameRecord.getMaxTime() && timer)) {
        gameRecords = new HashMap<>();
        timer = false; // Stop the timer if time is up
        currentPlayer = newPlayer();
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

            System.out.println("Starting game with player: " + currentPlayer.getGender() + " " + currentPlayer.getName()
                + ", Age: " + currentPlayer.generateAgeText() + ", Medical Training: "
                + currentPlayer.getMedicalTraining());

            setScreen(2);
            currentMaskId = imageManager.getRandomImage(); // Get a random mask id
            String path = imageManager.getImagePath(currentMaskId); // Get the path for the image
            imageSegmented.bildname = path; // Set the image path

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
        if (isSpielobjektBeiMaus(buttonJa) || isSpielobjektBeiMaus(buttonNein)) {

          setScreen(2);
          timer = false;

          // Save the game record
          gameRecords.put(gameCount, new GameRecord(
              currentMaskId,
              isSpielobjektBeiMaus(buttonJa) ? true : false,
              imageManager.isMaskCorrect(currentMaskId),
              elapsed_time,
              currentPlayer.getName()));

          gameCount++; // Increment the game count
          current_repetition++; // End of session logic, we want to save data only on peole who complete or on
                                // all

          if (current_repetition >= repetitions_per_session) {

            setScreen(4);
            current_repetition = 0; // Reset game count for the next session

            // Save data to files
            currentPlayer.saveToCSV();
            sessionRecord.addGames(gameRecords);
            sessionRecord.updateScores();
            sessionRecord.saveToCSV();
          }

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
        timerText.text = String.format("Timer: %.1f", GameRecord.getMaxTime() - elapsed_time);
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

  private static PlayerInfo newPlayer() {
    // Create a new game session
    String playerName = nameGenerator.getUniqueName();

    // Reset the screen 1 information
    genderF.bildname = "graphics/button_female_unselected.png";
    genderM.bildname = "graphics/button_male_unselected.png";
    genderD.bildname = "graphics/button_divers_unselected.png";
    medicalTrainingCheckBox.bildname = "graphics/checkbox_unchecked.png";

    // Set screen to 1
    setScreen(1);
    PlayerInfo player = new PlayerInfo(playerName);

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
    spielfeld.entfernen(nameText);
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

    spielfeld.hinzufügen(nameText);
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

  private static boolean isSpielobjektBeiMaus(Spielobjekt spielobjekt) {

    // Is the spielobjekt at the mouse position?
    return spielfeld.spielobjektBeiMaus == spielobjekt;

  }

}
