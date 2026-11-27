package src;

public class Main {
	//Creates a home screen and calls the methods required to get and display the save data
	public static void main(String[]args) {
		Home home = new Home();
		home.getSave(DataManager.readFile());
	}
}