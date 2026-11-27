package src;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ColumnShifter extends GameFunctions {
	
	private GameFunctions game;
	private Level level;
	private Piece[][] board;
	static ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
	
	//Sets variables and starts the process of shifting the whole board
	public ColumnShifter(Level level, GameFunctions game) {
		this.level = level;
		this.game = game;
		board = game.getBoard();
		findColumns();
	}

	//Checks every column to see if there is a popped piece in it; if true it calls another method to shift that column
	public void findColumns() {
		int count = 0;
		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				if (board[i][j].getIsPopped()) {
					count++;
				}
			}
			final int x = i;
			if (count > 0) {
				executorService.schedule(new Runnable() {
					public void run() {
						shiftColumn(level, x);
						while (checkForPopped(x)) {
							shiftColumn(level, x);
						}
					}
				}, 500, TimeUnit.MILLISECONDS);
			}
			count = 0;
		}
	}

	//Shifts the column down and creates new pieces to fill the empty spaces
	public void shiftColumn(Level level, int i) {	
		int lastPiece = -1;
		
		//Finds the top most piece that is popped in a column
		for (int j = 7; j > -1; j--) {
			if ((j - 1) > -1 && board[i][j].getIsPopped()) {
				if (!board[i][j - 1].getIsPopped()){
					lastPiece = j - 1;
				} else if ((j - 1) < 0) {
					lastPiece = -1;
				}
			}
		}
			
		//The lastPiece will be -1 if the only popped piece is at x position 0 so only a single new piece is required
		if (lastPiece == -1) {
			board[i][0] = randomizeNewPiece(i, 0);
			lastPiece = 0;
		}
		
		//Swaps the places of the lastPiece until it is at the bottom; calls another method to shift the rest of the column behind the lastPiece
		while (board[i][lastPiece + 1].getIsPopped() && lastPiece != -1) {
			board[i][lastPiece + 1] = board[i][lastPiece];
			shiftRestOfColumn(i, lastPiece);
			lastPiece++;
		}
		
		level.assignButtons();
		game.setDoneShifting(true);
		game.addSpecialPiece(level);
	}
	
	//Shifts all of the pieces above lastPiece down and creates a new piece at the top
	public void shiftRestOfColumn(int i, int lastPiece) {
		while (true) {
			if ((lastPiece - 1) < 0) {
				break;
			}
			board[i][lastPiece] = board[i][lastPiece - 1];
			lastPiece--;
		}
		board[i][0] = randomizeNewPiece(i, 0);
	}
	
	//Returns true if there are pieces in a column that are marked as popped
	public boolean checkForPopped(int i) {
		for (int j = 0; j < 8; j++) {
			if (board[i][j].getIsPopped()) {
				return true;
			}
		}
		return false;
	}
	
	//Creates a new Piece object at the specified position and with a random shape
	public Piece randomizeNewPiece(int i, int j) {
		int rand = (int) (Math.random() * 4) + 1;
		if (rand == 1) {
			return new Piece("Square", i, j);
		} else if (rand == 2) {
			return new Piece("Circle", i, j);
		} else if (rand == 3) {
			return new Piece("Diamond", i, j);
		} else {
			return new Piece("Triangle", i, j);
		}
	}
}