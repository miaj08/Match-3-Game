package src;

import java.net.URL;

public class Piece extends Main {
	
	private String color;
	private String shape;
	private int xLocation;
	private int yLocation;
	private boolean isPopped;
	private URL imageURL;
	
	//Creates pieces with their shape and position on the board
	public Piece(String shape, int xLocation, int yLocation) {
		this.shape = shape;
		this.xLocation = xLocation;
		this.yLocation = yLocation;
		determineColor();
		isPopped = false;
		determineImage();
	}
	
	//Used to initialize ColorClear pieces so that they have the correct shape and color
	public Piece(String shape, int xLocation, int yLocation, String colorIndicator) {
		this.shape = shape;
		this.xLocation = xLocation;
		this.yLocation = yLocation;
		if (colorIndicator.equals("Square")) {
			setColor("Blue");
		} else if (colorIndicator.equals("Circle")) {
			setColor("Red");
		} else if (colorIndicator.equals("Diamond")) {
			setColor("Green");
		} else if (colorIndicator.equals("Triangle")){
			setColor("Yellow");
		}
		isPopped = false;
		determineImage();
	}
	
	//Determines the shape of the piece based on what color it is
	public void determineColor() {
		if (shape.equals("Square")) {
			color = "Blue";
		} else if (shape.equals("Circle")) {
			color = "Red";
		} else if (shape.equals("Diamond")) {
			color = "Green";
		} else if (shape.equals("Triangle")){
			color = "Yellow";
		}
	}
	
	//Determines the icon that will be used based on the pieces shape or whether it is a special piece
	public void determineImage() {
		if (shape.equals("Square")) {
			imageURL = Piece.class.getResource("/images/BlueSquare.png");
		} else if (shape.equals("Circle")) {
			imageURL = Piece.class.getResource("/images/RedCircle.png");
		} else if (shape.equals("Diamond")) {
			imageURL = Piece.class.getResource("/images/GreenDiamond.png");
		} else if (shape.equals("Triangle")){
			imageURL = Piece.class.getResource("/images/YellowTriangle.png");
		} else if (shape.equals("VArrow")) {
			imageURL = Piece.class.getResource("/images/VerticalArrow.png");
		} else if (shape.equals("HArrow")) {
			imageURL = Piece.class.getResource("/images/HorizontalArrow.png");
		} else if (shape.equals("Bomb")) {
			imageURL = Piece.class.getResource("/images/Bomb.png");
		} else if (shape.equals("Lightning")) {
			if (color.equals("Blue")) {
				imageURL = Piece.class.getResource("/images/BlueLightning.png");
			} else if (color.equals("Red")) {
				imageURL = Piece.class.getResource("/images/RedLightning.png");
			} else if (color.equals("Green")) {
				imageURL = Piece.class.getResource("/images/GreenLightning.png");
			} else if (color.equals("Yellow")) {
				imageURL = Piece.class.getResource("/images/YellowLightning.png");
			}
		}
	}
	
	//Accessor Methods
	public String getColor() {
		return color;
	}
	
	public String getShape() {
		return shape;
	}
	
	public int getXLocation() {
		return xLocation;
	}
	
	public int getYLocation() {
		return yLocation;
	}
	
	public boolean getIsPopped() {
		return isPopped;
	}
	
	public URL getImageURL() {
		return imageURL;
	}
	
	//Mutator Methods
	public void setColor(String color) {
		this.color = color;
	}
	
	public void setShape(String shape) {
		this.shape = shape;
	}
	
	public void setXLocation(int xLocation) {
		this.xLocation = xLocation;
	}
	
	public void setYLocation(int yLocation) {
		this.yLocation = yLocation;
	}
	
	public void setIsPopped(boolean isPopped) {
		this.isPopped = isPopped;
	}
}