package org.cs.snake;

import java.awt.*;
import java.io.DataInputStream;
import java.io.IOException;

/**
 * Created by aad on 29.08.2016.
 */
class LoadInfo extends Thread {

	TextArea ta;
	String		fileName;

	LoadInfo (TextArea ta, String fileName) {
		this.ta = ta;
		this.fileName = fileName;
	}

	public void run () {
		String	info = "*** Info is not yet loaded ***\n",
			newInfo = "",
			line;
		ta.appendText (info);
		DataInputStream is;
		try {
			is = new DataInputStream (this.getClass().getClassLoader().getResourceAsStream(fileName));
			while ((line = is.readLine ()) != null) {
				newInfo += line + "\n";
				Thread.yield ();
			}
		} catch (IOException e) {
			ta.appendText ("*** IOException: while reading " + fileName + " ***\n");
		}
		ta.replaceText (newInfo, 0, info.length ());
	} // run

} // class LoadInfo
