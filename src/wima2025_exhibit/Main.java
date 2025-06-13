package wima2025_exhibit;

import java.awt.Color;

public class Main 
{
  /**
   * Einstiegspunkt des Programms.
   * 
   * @param args  Kommandozeilenparameter
   */
  public static void main( String[] args ) 
  {
    // Spielfeld erzeugen
    Spielfeld spielfeld = new Spielfeld();

    // Ein Spielobjekt erzeugen und dem Spielfeld hinzufügen
    Spielobjekt taskbeschreibung = new Spielobjekt();
    taskbeschreibung.text = "Für jedes Bild sage, ob das passt oder nicht... oder anderer Text";
    taskbeschreibung.textgrosse = 20f;
    taskbeschreibung.breite = 800;
    taskbeschreibung.höhe = 800;
    taskbeschreibung.positionX = 100;
    taskbeschreibung.positionY = 100;
    spielfeld.hinzufügen( taskbeschreibung );		

    // Ein Spielobjekt erzeugen und dem Spielfeld hinzufügen
    Spielobjekt bild = new Spielobjekt();
    bild.bildname = "Test.png";
    bild.breite = 750;
    bild.höhe = 750;
    bild.positionX = 100;
    bild.positionY = 150;
    spielfeld.hinzufügen( bild );		

    // Ein Spielobjekt erzeugen und dem Spielfeld hinzufügen
    Spielobjekt maske = new Spielobjekt();
    maske.bildname = "Test.png";
    maske.breite = bild.breite;
    maske.höhe = bild.höhe;
    maske.positionX = bild.positionX;
    maske.positionY = bild.positionY;
    spielfeld.hinzufügen( maske );

    // Text hinzufügen
    Spielobjekt text = new Spielobjekt();
    text.text = "Identifiziert diese Maske die gewünschten \n Bereiche des MRT-Bildes genau?";
    text.textgrosse = 20f;
    text.textfarbe = Color.BLACK;
    text.positionX = 1000; // Position auf der rechten Seite
    text.positionY = 300; // Oben rechts
    spielfeld.hinzufügen(text);

    // Button hinzufügen
    Spielobjekt buttonNein = new Spielobjekt();
    buttonNein.bildname = "Test.png";
    buttonNein.breite = 150;
    buttonNein.höhe = 50;
    buttonNein.positionX = 1000; // Position auf der rechten Seite
    buttonNein.positionY = 400; // Unterhalb des Textes
    spielfeld.hinzufügen(buttonNein);

    // Button hinzufügen
    Spielobjekt buttonJa = new Spielobjekt();
    buttonJa.bildname = "Test.png";
    buttonJa.breite = 150;
    buttonJa.höhe = 50;
    buttonJa.positionX = 1200; // Position auf der rechten Seite
    buttonJa.positionY = 400; // Unterhalb des Textes
    spielfeld.hinzufügen(buttonJa);

    // Hauptschleife
    while( true )
    {
      // Wenn auf Bild geklickt wird, Position ändern
      if( (spielfeld.spielobjektBeiMaus == bild) && spielfeld.linksGeklickt )
      {
        // bild.positionX += 50;
        // bild.positionY += 50;
        // spielfeld.linksGeklickt = false;
      }
      
      // Das Spielfeld neu zeichnen
      spielfeld.zeichnen();
      
      // Etwas warten
      spielfeld.warten( 50 );
    }
  }
}
