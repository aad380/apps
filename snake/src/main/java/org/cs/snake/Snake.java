package org.cs.snake;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Snake {

	static SnakeGame	manager;
	static String		infoFile = "readme.txt";
	static String		imagesPath = "images";

	static TextArea		aboutTextArea;

	public static void main (String args[]) {
		aboutTextArea = new TextArea ();
		aboutTextArea.setEditable (false);
		(new LoadInfo (aboutTextArea, infoFile)).start ();
		Frame	f = new Frame ("Snake");
		f.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				System.exit(0);
			}
		});
		Cell.initCells (imagesPath, f);
		manager = new SnakeGame (aboutTextArea);
		f.setLayout (new CardLayout ());
		f.add (manager, "manager");
		f.resize (600, 460);
		f.show ();
	}

} // class Snake

