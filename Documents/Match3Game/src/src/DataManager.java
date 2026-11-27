package src;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class DataManager extends Main {
	
	private static ArrayList<String> fileContents = new ArrayList<String>();

	//Reads SaveFile.text and puts each line in an ArrayList of Strings; checks for errors within the file like it being too short/big and a line being incomplete
	public static ArrayList<String> readFile() {
		File saveFile = new File("SaveFile.txt");
		fileContents.clear();
		
		try {
			Scanner input = new Scanner(saveFile);
			while (input.hasNextLine()) {
				fileContents.add(input.nextLine());
			}
			input.close();
		} catch (IOException e) {
			System.out.println("Save File Read Failed");
		}
		
		if (fileContents.size() < 5) {
			System.out.println("Error With Save File -- File Too Small");
			resetFile();
		} else if (fileContents.size() > 5) {
			System.out.println("Error With Save File -- File Too Big");
			resetFile();
		} else {
			for (int i = 0; i < fileContents.size(); i++) {
				if (i == 0 && fileContents.get(i).indexOf("Level " + (i + 1) + ": true") < 0) {
					System.out.println("Error With Save File -- Level 1 is False");
					resetLevel(i + 1);
				} else if (fileContents.get(i).indexOf("Level " + (i + 1) + ": ") < 0) {
					System.out.println("Error With Save File -- Error with Level " + (i + 1));
					resetLevel(i + 1);
				}
			}
		}
		
		return fileContents;
	}
	
	//Writes the contents of the ArrayList to SaveFile.txt
	public static void writeFile() {
		try {
			FileWriter writer = new FileWriter("SaveFile.txt");
			for (int i = 0; i < fileContents.size(); i++) {
				if (i == 4) {
					writer.write(fileContents.get(i));
				} else {
					writer.write(fileContents.get(i) + "\n");
				}
			}
			writer.close();
		} catch (IOException e) {
			System.out.println("Save File Write Failed");
		}
	}
	
	//Changes the ArrayList to update the access of a specified level to true
	public static void changeLevel(int level) {
		fileContents.remove(level - 1);
		fileContents.add(level - 1, "Level " + level + ": true");
		writeFile();
	}
	
	//Completely resets the file to its original state
	public static void resetFile() {
		fileContents.clear();
		
		for (int i = 0; i < 5; i++) {
			if (i == 0) {
				fileContents.add("Level " + (i + 1) + ": true");
			} else {
				fileContents.add("Level " + (i + 1) + ": false");
			}
		}
		
		writeFile();
	}
	
	//Resets a specific level so that it can be read properly
	public static void resetLevel(int level) {
		if (fileContents.remove(level - 1).indexOf("true") > -1) {
			fileContents.add(level - 1, "Level " + level + ": true");
		} else if (level == 1) {
			fileContents.add(level - 1, "Level " + level + ": true");
		} else {
			fileContents.add(level - 1, "Level " + level + ": false");
		}
		
		writeFile();
	}
}