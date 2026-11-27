package src;

import java.awt.Color;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.border.Border;

public class GameFunctions extends Main {
	
	private Piece[][] board = new Piece[8][8];
	private int score;
	private int moves;
	private boolean isMatch = false;
	private boolean doneShifting = true;
	private static ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
	
	//Starts the process of creating the board and beginning to play
	public GameFunctions() {
		createBoard();
	}
	
	//Creates the initial board for the start of the level using math.random to decide the pieces color
	public void createBoard() {
		for (int i = 0; i < board.length; i++) {		
			for (int j = 0; j < board[0].length; j++) {
				int rand = (int) (Math.random() * 4) + 1;
				if (rand == 1) {
					board[i][j] = new Piece("Square", i, j);
				} else if (rand == 2) {
					board[i][j] = new Piece("Circle", i, j);
				} else if (rand == 3) {
					board[i][j] = new Piece("Diamond", i, j);
				} else {
					board[i][j] = new Piece("Triangle", i, j);
				}
			}
		}
	}
	
	//Resets the board variable so that after the player wins or loses the game does not continue running methods
	public void deleteGame() {
		board = null;
	}
	
	//Returns true if a move the player has made created a match
	public boolean clearPieces(Level level, int ogI, int ogJ, int i, int j) {
		routineCheck(level);
		if (board[ogI][ogJ].getIsPopped() || board[i][j].getIsPopped()) {
			return true;
		}
		return false;
	}
	
	//Clears the initial matches before any moves are made and keeps checking to remove matches caused by falling pieces and/or player moves
	public void routineCheck(Level level) {
		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				checkAround(level, i, j);
			}
		}
		
		//The method runs itself again if it sees that there are still matches; waits 4 seconds in between running again
		if (isMatch && doneShifting) {
			startShifting(level);
			executorService.schedule(new Runnable() {
				public void run() {
					routineCheck(level);
				}
			}, 4000, TimeUnit.MILLISECONDS);
		} else {
			doneShifting = true;
		}
	}
	
	//Creates a ColumnShifter object which will move all of the pieces and create new pieces to fill in for matches
	public void startShifting(Level level) {
		doneShifting = false;
		executorService.schedule(new Runnable() {
			public void run() {
				new ColumnShifter(level, GameFunctions.this);
			}
		}, 2000, TimeUnit.MILLISECONDS);
		isMatch = false;
		level.assignButtons();
	}
	
	//Checks every piece on the board to see if one of the pieces next to it matches its shape; if true, it calls another method and passes the pieces that could be a potential match
	public void checkAround(Level level, int x, int y) {
		for (int r = x - 1; r < x + 2; r++) {
			for (int c = y - 1; c < y + 2; c++) {
				if (r < 8 && c < 8 && r > -1 && c > -1 && (r == x || c == y) && (r != x || r != c) && board[x][y].getShape().equals(board[r][c].getShape())) {
					investigateMatch(level, x, y, r, c);
				}
			}
		}
	}
	
	//Checks that there are at least 3 pieces in a row or column with the same shape; then it calls a different method and passes whether the match is horizontal or vertical
	public void investigateMatch(Level level, int x, int y, int i, int j) {
		String direction = "";
		String shape = board[x][y].getShape();
		
		if (i == x && (j == (y + 1))) {
			direction = "Vertical";
			if ((j + 1) < 8) {
				if (board[i][j + 1].getShape().equals(shape)) {
					isMatch = true;
					markMatches(level, direction, x, y);
				}
			}
		} 
		if (i == (x + 1) && j == y) {
			direction = "Horizontal";
			if ((i + 1) < 8) {
				if (board[i + 1][j].getShape().equals(shape)) {
					isMatch = true;
					markMatches(level, direction, x, y);
				}
			}
		}
	}
	
	//Changes the attributes of all pieces in the match and counts the amount of pieces in one match; if the amount is over 3 then it calls another method to create a new special piece
	public void markMatches(Level level, String direction, int i, int j) {
		String shape = board[i][j].getShape();
		int count = 0;
		
		if (direction.equals("Vertical")) {	
			int x = j;
			while (true) {
				if (x < 8 && board[i][x].getShape().equals(shape)) {	
					if (!board[i][x].getIsPopped()) {
						score += 5;
						count++;
					}
					board[i][x].setIsPopped(true);
					blinkPiece(level, i, x);
				} else {
					break;
				}
				x++;
			}
		}
			
		if (direction.equals("Horizontal")) {
			int x = i;
			while (true) {
				if (x < 8 && board[x][j].getShape().equals(shape)) {
					if (!board[x][j].getIsPopped()) {
						score += 5;
						count++;
					}
					board[x][j].setIsPopped(true);
					blinkPiece(level, x, j);
				} else {
					break;
				}
				x++;
			}
		}
		
		if (count == 4) {
			if (direction.equals("Vertical")) {
				setSpecialPiece("VArrow", i, j, shape);
				score += 10;
			} else {
				setSpecialPiece("HArrow", i, j, shape);					
				score += 10;
			}
		} else if (count > 4) {
			if (direction.equals("Vertical")) {
				setSpecialPiece("Lightning", i, j, shape);
				score += 15;
			} else {
				setSpecialPiece("Bomb", i, j, shape);					
				score += 15;
			}
		}

		//Updates the score counter
		executorService.schedule(new Runnable() {
			public void run() {
				level.updateScore(score);
			}
		}, 500, TimeUnit.MILLISECONDS);
	}
	
	ArrayList<Piece> pieces = new ArrayList<Piece>();
	
	//Adds a new special piece to a list of special pieces that will be added to the board
	public void setSpecialPiece(String type, int i, int j, String color) {
		if (type.equals("VArrow")) {
			pieces.add(new VerticalClear(i, j));
		} else if (type.equals("HArrow")) {
			pieces.add(new HorizontalClear(i, j));
		} else if (type.equals("Bomb")) {
			pieces.add(new BombClear(i, j));
		} else {
			pieces.add(new ColorClear(color, i, j));
		}
	}
	
	//Puts the special pieces from the pieces list onto the board; this occurs after all of the pieces are shifted downward
	public void addSpecialPiece(Level level) {
		if (!pieces.isEmpty()) {
			for (int i = 0; i < pieces.size(); i++) {
				board[pieces.get(i).getXLocation()][pieces.get(i).getYLocation()] = pieces.get(i);
			}
		}
		pieces = null;
		pieces = new ArrayList<Piece>();
		level.assignButtons();
	}
	
	//Marks all of the pieces in a column; changing their attributes and adding to the score
	public void verticalClear(Level level, int i) {
		for (int j = 0; j < 8; j++) {
			if (!board[i][j].getIsPopped()) {
				score += 5;
			}
			board[i][j].setIsPopped(true);
			blinkPiece(level, i, j);
		}
	}
	
	//Marks all of the pieces in a row; changing their attributes and adding to the score
	public void horizontalClear(Level level, int j) {
		for (int i = 0; i < 8; i++) {
			if (!board[i][j].getIsPopped()) {
				score += 5;
			}
			board[i][j].setIsPopped(true);
			blinkPiece(level, i, j);
		}
	}
	
	//Marks all 8 of the pieces around a specified piece; changing their attributes and adding to the score
	public void bombClear(Level level, int i, int j) {
		for (int r = i - 1; r < i + 2; r++) {
			for (int c = j - 1; c < j + 2; c++) {
				if (r < 8 && c < 8 && r > -1 && c > -1) {
					if (!board[r][c].getIsPopped()) {
						score += 5;
					}
					board[r][c].setIsPopped(true);
					blinkPiece(level, r, c);
				}
			}
		}
	}
	
	//Marks all of the pieces on the board with a specified shape; changing their attributes and adding to the score
	public void colorClear(Level level, int i, int j) {
		String color = board[i][j].getColor();
		String shape = "";
		
		if (color.equals("Blue")) {
			shape = "Square";
		} else if (color.equals("Red")) {
			shape = "Circle";
		} else if (color.equals("Green")) {
			shape = "Diamond";
		} else if (color.equals("Yellow")){
			shape = "Triangle";
		}
		
		for (int r = 0; r < 8; r++) {
			for (int c = 0; c < 8; c++) {
				if (board[r][c].getShape().equals(shape)) {
					if (!board[r][c].getIsPopped()) {
						score += 5;
					}
					board[r][c].setIsPopped(true);
					blinkPiece(level, r, c);
				}
			}
		}
		
		score += 5;
		board[i][j].setIsPopped(true);
		blinkPiece(level, i, j);
	}
	
	//Changes the icon of a piece to white or gray 4 times with a half-second delay in between; happens when a piece has been popped
	public void blinkPiece(Level level, int i, int j) {
		ImageIcon white = new ImageIcon(GameFunctions.class.getResource("/images/White.png"));
		ImageIcon gray = new ImageIcon(GameFunctions.class.getResource("/images/Gray.png"));
		
		level.getButton(i, j).setIcon(gray);
		executorService.schedule(new Runnable() {
			public void run() {
				level.getButton(i, j).setIcon(white);
			}
		}, 500, TimeUnit.MILLISECONDS);
		executorService.schedule(new Runnable() {
			public void run() {
				level.getButton(i, j).setIcon(gray);
			}
		}, 1000, TimeUnit.MILLISECONDS);
		executorService.schedule(new Runnable() {
			public void run() {
				level.getButton(i, j).setIcon(white);
			}
		}, 1500, TimeUnit.MILLISECONDS);
	}
	
	Border blackBorder = BorderFactory.createLineBorder(new Color(0, 0, 0), 5);
	Border whiteBorder = BorderFactory.createLineBorder(new Color(255, 255, 255), 5);
	Border defaultBorder = BorderFactory.createLineBorder(new Color(0, 0, 0), 1);
	
	//Takes a button that was clicked and marks it if no other piece is selected or un-marks pieces if a piece is already selected; checks if the piece is a special piece and initiates its method if true
	public void pieceClicked(Level level, JButton button) {
		String name = button.getName();
		int i = Integer.parseInt(name.substring(1, 2));
		int j = Integer.parseInt(name.substring(2));
		
		JButton selected = checkSelected(level);
		
		if (board[i][j].getShape().equals("VArrow")) {
			verticalClear(level, i);
			specialPieceSetup(level, selected);
		} else if (board[i][j].getShape().equals("HArrow")) {
			horizontalClear(level, j);
			specialPieceSetup(level, selected);
		} else if (board[i][j].getShape().equals("Bomb")) {
			bombClear(level, i, j);
			specialPieceSetup(level, selected);
		} else if (board[i][j].getShape().equals("Lightning")) {
			colorClear(level, i, j);
			specialPieceSetup(level, selected);
		} else if (selected == null){
			markPiecesAround(level, button);
			button.setBorder(blackBorder);
		} else {
			String selectedName = selected.getName();
			int x = Integer.parseInt(selectedName.substring(1, 2));
			int y = Integer.parseInt(selectedName.substring(2));
			
			//Checks if the piece clicked is a possible move the player can make
			if ((i == x && j == y + 1) || (i == x && j == y - 1) || (i == x + 1 && j == y) || (i == x - 1 && j == y)) {
				pieceMoved(level, x, y, i, j);
			}
			unMarkPieces(level, selected);
		}
	}
	
	//Checks if the move the player made is a match; if false it moves the piece back after a half-second; updates the move counter if a match is made
	public void pieceMoved(Level level, int ogI, int ogJ, int i, int j) {
		Piece temp = board[i][j];
		board[i][j] = board[ogI][ogJ];
		board[ogI][ogJ] = temp;
		level.assignButtons();
		
		if (!clearPieces(level, ogI, ogJ, i, j)) {
			executorService.schedule(new Runnable() {
				public void run() {
					Piece temp1 = board[i][j];
					board[i][j] = board[ogI][ogJ];
					board[ogI][ogJ] = temp1;
					level.assignButtons();
				}
			}, 500, TimeUnit.MILLISECONDS);
		} else {
			moves--;
		}
		level.updateMoves(moves);
	}
	
	//Checks if any of the buttons on the board is selected; returns the button that is selected if found
	public JButton checkSelected(Level level) {
		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				if (level.getButton(i, j).getBorder().equals(blackBorder)) {
					return level.getButton(i, j);
				}
			}
		}
		return null;
	}
	
	//Changes the border to be highlighted of the pieces to the left, right, top, and bottom of the selected piece
	public void markPiecesAround(Level level, JButton button) {
		String name = button.getName();
		int x = Integer.parseInt(name.substring(1, 2));
		int y = Integer.parseInt(name.substring(2));
		
		for (int i = x - 1; i < x + 2; i++) {
			for (int j = y - 1; j < y + 2; j++) {
				if (i < 8 && j < 8 && i > -1 && j > -1) {
					if ((i == x || j == y) && (i != x || j != y)) {
						level.getButton(i, j).setBorder(whiteBorder);
					}
				}
			}
		}
	}
	
	//Changes the border to the default of the pieces border to the left, right, top, and bottom of the selected piece
	public void unMarkPieces(Level level, JButton button) {
		String name = button.getName();
		int x = Integer.parseInt(name.substring(1, 2));
		int y = Integer.parseInt(name.substring(2));
		
		for (int i = x - 1; i < x + 2; i++) {
			for (int j = y - 1; j < y + 2; j++) {
				if (i < 8 && j < 8 && i > -1 && j > -1) {
					level.getButton(i, j).setBorder(defaultBorder);
				}
			}
		}
	}
	
	//Adds special pieces to the board at the beginning of the game based on random numbers
	public void addInitialSpecialPiece() {
		for (int i = 0; i < 5; i++) {
			int typeNum = (int) (Math.random() * 4) + 1;
			int x = (int) (Math.random() * 7);
			int y = (int) (Math.random() * 7);
			
			String type = "";
			String color = "";
			
			if (typeNum == 1) {
				type = "HArrow";
			} else if (typeNum == 2) {
				type = "VArrow";
			} else if (typeNum == 3) {
				type = "Bomb";
			} else {
				type = "Lightning";
				int rand = (int) (Math.random() * 4) + 1;
				
				if (rand == 1) {
					color = "Square";
				} else if (rand == 2) {
					color = "Circle";
				} else if (rand == 3) {
					color = "Diamond";
				} else {
					color = "Triangle";
				}
			}
			
			setSpecialPiece(type, x, y, color);
		}
	}
	
	//Code that is called after every special piece is clicked
	public void specialPieceSetup(Level level, JButton selected) {
		isMatch = true;
		routineCheck(level);
		moves--;
		level.updateMoves(moves);
		level.updateScore(score);
		level.assignButtons();
		
		if (selected != null) {
			unMarkPieces(level, selected);
		}
	}
	
	//Sets the variables to the correct value corresponding to the level that the user is on
	public void setLevel(int level) {
		if (level == 1) {
			moves = -1;
			score = 0;
		} else if (level == 2) {
			moves = 10;
			score = 0;
		} else if (level == 3) {
			moves = 20;
			score = 0;
		} else if (level == 4) {
			moves = 50;
			score = 0;
		} else {
			moves = 50;
			score = 0;
			addInitialSpecialPiece();
		}
	}
	
	//Returns the Piece object at integers i and j
	public Piece getPiece(int i, int j) {
		return board[i][j];
	}
	
	//Returns the board object
	public Piece[][] getBoard() {
		return board;
	}
	
	//Allows other classes to set the value of doneShifting
	public void setDoneShifting(boolean doneShifting) {
		this.doneShifting = doneShifting;
	}
}