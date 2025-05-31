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
		Spielobjekt testobjekt = new Spielobjekt();
		testobjekt.bildname = "Test.png";
		testobjekt.breite = 200;
		testobjekt.höhe = 100;
		testobjekt.positionX = 200;
		testobjekt.positionY = 150;
		testobjekt.text = "Klick mich!";
		testobjekt.textfarbe = Color.WHITE;
		spielfeld.hinzufügen( testobjekt );		
		
		// Hauptschleife
		while( true )
		{
			// Wenn auf Testobjekt geklickt wird, Position ändern
			if( (spielfeld.spielobjektBeiMaus == testobjekt) && spielfeld.linksGeklickt )
			{
				testobjekt.positionX += 50;
				testobjekt.positionY += 50;
				spielfeld.linksGeklickt = false;
			}
			
			// Das Spielfeld neu zeichnen
			spielfeld.zeichnen();
			
			// Etwas warten
			spielfeld.warten( 50 );
		}
	}
}
