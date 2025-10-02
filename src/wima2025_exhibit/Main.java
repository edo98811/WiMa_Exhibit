package wima2025_exhibit;

/*
* Important notes about the program:
* the info on how the csv should be structured are in the class related to each object that then is saved (Round, Player)
* The info on how the csv should be structured for the images is in the ImageManager class
* The relative paths are relative to the source foler of the project:  src/wima2025_exhibit/images
 */
import java.util.*;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.Color;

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
  public static final int repetitionsPerSession = 20; // Number of games per session
  public static final int updateFrequency = 40; // How often to update the game state in milliseconds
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
  public static final Spielobjekt agePrefixText = new Spielobjekt();
  public static final Spielobjekt ageText = new Spielobjekt();
  public static final Spielobjekt genderText = new Spielobjekt();
  public static final Spielobjekt genderF = new Spielobjekt();
  public static final Spielobjekt genderM = new Spielobjekt();
  public static final Spielobjekt genderD = new Spielobjekt();
  public static final Spielobjekt medicalTrainingCheckBox = new Spielobjekt();
  public static final Spielobjekt medicalTrainingText = new Spielobjekt();
  public static final Spielobjekt buttonStart = new Spielobjekt();
  public static final Spielobjekt headerImage = new Spielobjekt();
  public static final Spielobjekt headerText = new Spielobjekt();
  public static final Spielobjekt descriptionText = new Spielobjekt();
  static Spielobjekt ageCombinedText = new Spielobjekt();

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
    System.out.println(screenSize);
    final int screenWIdth = (int) screenSize.getWidth();
    final int screenHeight = (int) screenSize.getHeight();

    // Constants for layout
    final int screenCenterX = screenWIdth / 2;
    final int verticalSpacing = screenHeight / 8;
    final int startY = screenHeight / 6;

    final int buttonWidth = 200;
    final int buttonHeight = 100;
    final int checkboxSize = 50;

    final int imageHeight = 700;
    final int imageWidth = 500;

    final int startX = screenCenterX - 700;
    final int endX = screenCenterX + 700;

    // Position restart button and name text (common to all screens)
    restartButton.positionX = screenWIdth - 450;
    restartButton.positionY = screenHeight - 160;
    restartButton.breite = 400;
    restartButton.höhe = 50;

    // Spielobjekt ageText = new Spielobjekt();
    nameText.textgrosse = 30f;
    nameText.textfarbe = new Color(0, 0, 128);
    nameText.text = "";

    // Restart button
    restartButton.bildname = "graphics/button_erneut_starten.png";
    restartButton.breite = 400;
    restartButton.höhe = 100;

    // Screen1 objects
    // Header image
    headerImage.bildname = "graphics/header_logo.png"; // Replace with actual file path**
    headerImage.breite = 300;
    headerImage.höhe = 300;
    headerImage.positionX = 50;
    headerImage.positionY = 50;
    headerText.textfarbe = new Color(0, 0, 87);

    // Header text
    headerText.text = "Willkommen zum Maskenball-Spiel!";
    headerText.textgrosse = 60f;
    headerText.positionX = headerImage.positionX + headerImage.breite + 20;

    float imageCenterY = headerImage.positionY + headerImage.höhe / 2;
    float headerTextHeight = 60f; // approx height
    headerText.positionY = (int)(imageCenterY - headerTextHeight / 2);

    // Description text (below header text)
    descriptionText.text = "Bitte geben Sie die folgenden Informationen an, bevor Sie das Spiel starten.";
    descriptionText.textgrosse = 30f;
    descriptionText.textfarbe = new Color(0, 0, 128);
    descriptionText.positionX = headerText.positionX;
    descriptionText.positionY = (int)(headerText.positionY + headerTextHeight + 10);

    // Spielobjekt agePlus = new Spielobjekt();
    agePlus.bildname = "graphics/button_plus.png";
    agePlus.breite = checkboxSize;
    agePlus.höhe = checkboxSize;

    // Spielobjekt ageMinus = new Spielobjekt();
    ageMinus.bildname = "graphics/button_minus.png";
    ageMinus.breite = checkboxSize;
    ageMinus.höhe = checkboxSize;

    // Spielobjekt ageText = new Spielobjekt();
    agePrefixText.text = "Wie alt sind Sie?";
    agePrefixText.textgrosse = 30f;

    ageText.text = "25 Jahre alt";
    ageText.textgrosse = 30f;
    ageText.textfarbe = new Color(0, 0, 128);

    // Spielobjekt genderText = new Spielobjekt();
    genderText.text = "Wie ist Ihr Geschlecht?";
    genderText.textgrosse = 30f;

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
    // genderD.bildname = "graphics/button_divers_unselected.png";
    // genderD.text = "Divers";
    genderD.breite = buttonWidth;
    genderD.höhe = buttonHeight;

    // Spielobjekt medicalTrainingCheckBoxFalse = new Spielobjekt();
    medicalTrainingCheckBox.bildname = "graphics/checkbox_unchecked.png";
    medicalTrainingCheckBox.breite = checkboxSize;
    medicalTrainingCheckBox.höhe = checkboxSize;

    // Spielobjekt medicalTrainingText = new Spielobjekt();
    medicalTrainingText.text = "Haben Sie eine medizinische Ausbildung?";
    medicalTrainingText.textgrosse = 30f;
    medicalTrainingText.breite = checkboxSize;
    medicalTrainingText.höhe = checkboxSize;

    // Spielobjekt buttonStart = new Spielobjekt();
    buttonStart.bildname = "graphics/button_start.png";
    buttonStart.breite = buttonWidth;
    buttonStart.höhe = buttonHeight;

    // Screen 1 positions
    // Name Text
    // nameText.positionX = startX + 250;
    // nameText.positionY = startY;
    // nameText.textfarbe = Color.RED;

     // Age Prefix Text
    agePrefixText.positionX = startX;
    agePrefixText.positionY = startY + 2 * verticalSpacing;

    // Age Text
    ageText.positionX = startX + 300 ;
    ageText.positionY = agePrefixText.positionY;

    // Age Minus Button
    ageMinus.positionX = endX - checkboxSize - 100;
    ageMinus.positionY = agePrefixText.positionY - checkboxSize / 2 - 15;

    // Age Plus Button
    agePlus.positionX = endX - checkboxSize;
    agePlus.positionY = agePrefixText.positionY - checkboxSize / 2 - 15;

    // Gender Text
    genderText.positionX = startX;
    genderText.positionY = agePrefixText.positionY + verticalSpacing;

    // Gender Buttons
    genderF.positionX = endX - 40 - 3 * buttonWidth;
    genderF.positionY = genderText.positionY  - buttonHeight / 2 - 15;

    genderM.positionX = endX - 20 - 2 * buttonWidth;
    genderM.positionY = genderText.positionY  - buttonHeight / 2 - 15;

    genderD.positionX = endX - buttonWidth;
    genderD.positionY = genderText.positionY  - buttonHeight / 2 - 15;

    // Medical Training Text
    medicalTrainingText.positionX = startX;
    medicalTrainingText.positionY = genderText.positionY + verticalSpacing;

    // Checkbox
    medicalTrainingCheckBox.positionX = endX - checkboxSize;
    medicalTrainingCheckBox.positionY = medicalTrainingText.positionY  - checkboxSize / 2 - 15;

    // Start Button
    buttonStart.positionX = screenCenterX - buttonWidth / 2;
    buttonStart.positionY = medicalTrainingText.positionY + verticalSpacing;

    // Screen 2
    // Spielobjekt textDescription = new Spielobjekt();
    textDescription.textgrosse = 25f;

    // Spielobjekt arrowRight = new Spielobjekt();
    arrowRight.bildname = "graphics/arrow_right.png";
    arrowRight.text = "Links";
    arrowRight.textgrosse = 30f;
    arrowRight.breite = 100;
    arrowRight.höhe = 50;

    // Spielobjekt arrowLeft = new Spielobjekt();
    arrowLeft.bildname = "graphics/arrow_left.png";
    arrowLeft.text = "Rechts";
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
    image.positionX = startX; // Center the image on the left side
    image.positionY = startY;

    // Arrows at top-left and top-right of the image
    arrowLeft.positionX = image.positionX; // 40 - 50 - 10 = -20 (adjust if needed)
    arrowLeft.positionY = image.positionY - 20 - arrowLeft.höhe / 2;

    arrowRight.positionX = image.positionX + imageWidth - arrowRight.breite;
    arrowRight.positionY = image.positionY - 20 - arrowRight.höhe / 2;

    // Text to the right of the image
    textDescription.positionX = screenCenterX + 40;
    textDescription.positionY = startY + verticalSpacing;

    // Next button
    buttonNext.positionX = textDescription.positionX - 20;
    buttonNext.positionY = textDescription.positionY + textDescription.höhe + 150;

    // position name text
    nameText.positionX = buttonNext.positionX + 20;
    nameText.positionY = buttonNext.positionY + 150;

    // Screen 3
    // Spielobjekt textFrage = new Spielobjekt();
    textFrage.text = "Identifiziert diese Maske das gewünschte Organ im Bild genau?";
    textFrage.textgrosse = 25f;

    // Spielobjekt imageSegmented = new Spielobjekt();
    imageSegmented.bildname = "Test.png";
    imageSegmented.breite = imageWidth;
    imageSegmented.höhe = imageHeight;

    // Spielobjekt timer = new Spielobjekt();
    timerText.text = "Timer";
    timerText.textgrosse = 30f;
    timerText.breite = 0;
    timerText.höhe = 50;

    // Spielobjekt buttonNein = new Spielobjekt();
    buttonNein.bildname = "graphics/button_nein.png";
    buttonNein.breite = buttonWidth;
    buttonNein.höhe = buttonHeight;

    // Spielobjekt buttonJa = new Spielobjekt();
    buttonJa.bildname = "graphics/button_ja.png";
    buttonJa.breite = buttonWidth;
    buttonJa.höhe = buttonHeight;

    textFrage.breite = 250;
    textFrage.höhe = 50;

    // Positioning for Screen 3
    // Timer
    timerText.positionX = endX - timerText.breite;
    timerText.positionY = startY;

    imageSegmented.positionX = startX; // Center the image on the left side
    imageSegmented.positionY = startY;

    // Text to the right of the image
    textFrage.positionX = screenCenterX + 40;
    textFrage.positionY = startY + verticalSpacing; // To avoid having the button directly after the start button
                                                      // and risk double click

    // Buttons below the text
    buttonNein.positionX = textFrage.positionX - 20; // Align left with text
    buttonNein.positionY = textFrage.positionY + textFrage.höhe + 20; // Space below text

    buttonJa.positionX = buttonNein.positionX + buttonNein.breite + 20; // Next to Nein
    buttonJa.positionY = buttonNein.positionY;

    // Screen 4
    dankeText.text = "Danke für Ihre Teilnahme!";
    dankeText.positionX = startX;
    dankeText.positionY = startY + 2 * verticalSpacing;

    imageManager.readImages(); // Load images from CSV file
    newGame();
    PlayerRecord currentPlayer = new PlayerRecord(nameGenerator.getUniqueName()); // Create a new player with a unique
                                                                                  // name
    nameText.text = "Ihr Spielname ist: " + currentPlayer.getName();
    int currentMaskId = 0; // Placeholder for current mask id
    boolean timer = false;
    int currentRepetition = 0; // Placeholder for current game number
    boolean alreadyPressed = false; // To track if the mouse was already pressed to avoid multiple clicks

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
        ageText.text = currentPlayer.generateAgeText();
        nameText.text = "Ihr Spielname ist: " + currentPlayer.getName();
        currentRepetition = 0;
      }

      // WHen the mouse is clicked
      if (spielfeld.linksGeklickt && !alreadyPressed) {

        // Set to true to avoid multiple clicks
        alreadyPressed = true;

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
            boolean hasGender = !Objects.equals(currentPlayer.getGender(), "");
            boolean hasAge = currentPlayer.getAge() > 0;
            boolean hasMedical = currentPlayer.getMedicalTraining();
          if (hasGender && hasAge) {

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
          currentRepetition++;

          // End of game logic
          if (currentRepetition >= repetitionsPerSession) {

            setScreen(4);
            currentRepetition = 0; // Reset game count for the next session
          }

          // Get a new mask for the next round
          currentMaskId = getRandomMask();
        }
      } else {

        // Reset the pressed flag if the mouse is released
        alreadyPressed = false;
      }

      // Logic for timer
      if (timer == true) {

        elapsed_time += updateFrequency / 1000f; // Update the loop time (update frequency in seconds)

        // Update timer display
        timerText.text = String.format("Timer: %.1f", RoundRecord.getMaxTime() - elapsed_time);
      }

      // Das Spielfeld neu zeichnen
      spielfeld.zeichnen();

      // Etwas warten
      spielfeld.warten(updateFrequency);
    }
  }

  private static final Map<String, String> organTranslationMap = new HashMap<>();
  static {
      organTranslationMap.put("heart", "Herz");
      organTranslationMap.put("lung", "Lunge");
      organTranslationMap.put("liver", "Leber");
      organTranslationMap.put("stomach", "Magen");
      organTranslationMap.put("kidney", "Niere");
  }

  /**
   * Selects a new random mask and image, updates the corresponding image paths,
   * and returns the ID of the selected mask.
   *
   * @return the ID of the newly selected mask
   */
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

  // Dynamically update organ name
    String organName = imageManager.getOrgan(newMaskId);
    String organNameGerman = organTranslationMap.getOrDefault(organName, organName);

    if (organNameGerman == null) {
        organNameGerman = "unbekanntes Organ";
    }

    // String formattedOrganName = "<b><color=red>" + organNameGerman + "</color></b>";

    textDescription.text = "Der Pfeil zeigt auf ein Organ (" + organNameGerman + ") im medizinischen Bild.\n" +
        "Entscheide für dieses eine Organ, ob die gezeigte Maske\n" +
        "die Grenzen des Organs präzise und vollständig abbildet.\n" ;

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
    spielfeld.entfernen(headerImage);
    spielfeld.entfernen(headerText);
    spielfeld.entfernen(descriptionText);
    spielfeld.entfernen(agePrefixText);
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
    spielfeld.hinzufügen(headerImage);
    spielfeld.hinzufügen(headerText);
    spielfeld.hinzufügen(descriptionText);
    // spielfeld.hinzufügen(nameText);
    spielfeld.hinzufügen(agePlus);
    spielfeld.hinzufügen(ageMinus);
    spielfeld.hinzufügen(agePrefixText);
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
  private static boolean isSpielobjektBeiMaus(Spielobjekt spielObjekt) {
    return spielfeld.spielobjektBeiMaus == spielObjekt;
  }

}
