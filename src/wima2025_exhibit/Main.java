package wima2025_exhibit;

import java.awt.Color;
import java.util.List;
import java.util.ArrayList;

// import org.json.JSONArray;
// import org.json.JSONObject;

public class Main {
  /**
   * Einstiegspunkt des Programms.
   * 
   * @param args Kommandozeilenparameter
   */
  public static void main(String[] args) {

    // Spielfeld erzeugen
    Spielfeld spielfeld = new Spielfeld();

    // Startbutton
    Spielobjekt buttonStart = new Spielobjekt();
    buttonStart.bildname = "button_start.png";
    // buttonStart.text = "Start";
    buttonStart.breite = 200;
    buttonStart.höhe = 100;
    buttonStart.positionX = 700; // Position auf der rechten Seite
    buttonStart.positionY = 400; // Unterhalb des Textes

    // Ein Spielobjekt erzeugen und dem Spielfeld hinzufügen
    Spielobjekt textFrage = new Spielobjekt();
    textFrage.text = "Task beschreibung...";
    textFrage.textgrosse = 20f;
    textFrage.breite = 800;
    textFrage.höhe = 800;
    textFrage.positionX = 100;
    textFrage.positionY = 100;

    // Ein Spielobjekt erzeugen und dem Spielfeld hinzufügen
    Spielobjekt bild = new Spielobjekt();
    bild.bildname = "Test.png";
    bild.breite = 750;
    bild.höhe = 750;
    bild.positionX = 100;
    bild.positionY = 150;

    // Ein Spielobjekt erzeugen und dem Spielfeld hinzufügen
    Spielobjekt maske = new Spielobjekt();
    maske.bildname = "Test.png";
    maske.breite = bild.breite;
    maske.höhe = bild.höhe;
    maske.positionX = bild.positionX;
    maske.positionY = bild.positionY;

    // Text hinzufügen
    Spielobjekt textOben = new Spielobjekt();
    textOben.text = "Identifiziert diese Maske die gewünschten \nBereiche des MRT-Bildes genau?";
    textOben.textgrosse = 20f;
    textOben.textfarbe = Color.BLACK;
    textOben.positionX = 1000; // Position auf der rechten Seite
    textOben.positionY = 300; // Oben rechts

    // Button hinzufügen
    Spielobjekt buttonNein = new Spielobjekt();
    buttonNein.bildname = "button_nein.png";
    buttonNein.breite = 200;
    buttonNein.höhe = 100;
    buttonNein.positionX = 1000; // Position auf der rechten Seite
    buttonNein.positionY = 400; // Unterhalb des Textes

    // Button hinzufügen
    Spielobjekt buttonJa = new Spielobjekt();
    buttonJa.bildname = "button_ja.png";
    buttonJa.breite = 200;
    buttonJa.höhe = 100;
    buttonJa.positionX = 1200; // Position auf der rechten Seite
    buttonJa.positionY = 400; // Unterhalb des Textes

    // JSONObject results = new JSONObject();
    // maybe load if already exists, to append

    // Liste der verfügbaren Bilder hinzufügen
    List<String> availableImages = new ArrayList<>();

    // Verzeichnis durchsuchen und alle Bilddateien hinzufügen
    String suffix = ".png";

    java.io.File imageFolder = new java.io.File("src/wima2025_exhibit/images");
    if (imageFolder.exists() && imageFolder.isDirectory()) {
      for (java.io.File file : imageFolder.listFiles()) {
        if (file.isFile() && (file.getName().endsWith(suffix))) {
          availableImages.add("images/" + file.getName());
        }
      }
    }

    List<String> availableMasks = new ArrayList<>();

    java.io.File maskFolder = new java.io.File("src/wima2025_exhibit/masks");
    if (maskFolder.exists() && maskFolder.isDirectory()) {
      for (java.io.File file : maskFolder.listFiles()) {
        if (file.isFile() && (file.getName().endsWith(suffix))) {
          availableMasks.add("masks/" + file.getName());
        }
      }
    }

    System.out.println("Available images: " + availableImages);
    System.out.println("Available masks: " + availableMasks);

    boolean ingame = false;
    boolean updateimages = true;
    int score = 0;
    int clicked = 0;
    int gameid = 0; // Fur data speichern
    String randomImage = "";
    String randomMask = "";

    // Fang mit start button an
    spielfeld.hinzufügen(buttonStart);
    spielfeld.zeichnen();

    // Überprüfen, ob Bilder und Masken verfügbar sind
    if (availableImages.isEmpty() || availableMasks.isEmpty()) {
      throw new IllegalStateException("Images or masks are not available.");
    }

    // Hauptschleife
    while (true) {

      // Wenn auf Bild geklickt wird, Position ändern
      if (spielfeld.linksGeklickt) {

        // Wenn nicht im Spiel, dann start
        if (!ingame && spielfeld.spielobjektBeiMaus == buttonStart) {

          ingame = true; // Spiel starten
          clicked = 0; // Reset clicked
          score = 0; // Reset score
          gameid++; // New game
          updateimages = true; // Update images

          spielfeld.entfernen(buttonStart); // Startbutton entfernen

          // Neue Spielobjekte erzeugen
          spielfeld.hinzufügen(textFrage);
          spielfeld.hinzufügen(bild);
          spielfeld.hinzufügen(maske);
          spielfeld.hinzufügen(textOben);
          spielfeld.hinzufügen(buttonNein);
          spielfeld.hinzufügen(buttonJa);

        } else if (ingame) { // ingame

          if (spielfeld.spielobjektBeiMaus == buttonJa || spielfeld.spielobjektBeiMaus == buttonNein) {

            // Wenn auf Ja oder Nein geklickt wird
            if (spielfeld.spielobjektBeiMaus == buttonJa) {
              // score logic
            }
            if (spielfeld.spielobjektBeiMaus == buttonNein) {
              // score logic
            }

            clicked++;
            updateimages = true;
          }
          if (clicked >= 5) { // if game should end

            ingame = false;

            spielfeld.hinzufügen(buttonStart);

            // delete objects
            spielfeld.entfernen(textFrage);
            spielfeld.entfernen(bild);
            spielfeld.entfernen(maske);
            spielfeld.entfernen(textOben);
            spielfeld.entfernen(buttonNein);
            spielfeld.entfernen(buttonJa);

            // TODO: save score

          }
        }
        if (updateimages) { // Sollen die Bilder aktualisiert werden?

          randomImage = availableImages.get((int) (Math.random() * availableImages.size()));
          System.out.println("Random image selected: " + randomImage);
          bild.bildname = randomImage; // Neues Bild setzen

          randomMask = availableMasks.get((int) (Math.random() * availableMasks.size()));
          System.out.println("Random mask selected: " + randomMask);
          maske.bildname = randomMask; // Neue Maske setzen

          updateimages = false;
        }
        spielfeld.linksGeklickt = false;
      }
      // Das Spielfeld neu zeichnen
      spielfeld.zeichnen();

      // Etwas warten
      spielfeld.warten(50);
    }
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
