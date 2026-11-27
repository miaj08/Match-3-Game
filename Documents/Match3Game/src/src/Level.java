package src;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.border.Border;

public class Level {
	
	private int level;
	private JFrame frame;
	private JButton[][] buttons = new JButton[8][8];
	private GridBagConstraints gbc = new GridBagConstraints();
	private GameFunctions game = new GameFunctions();
	private JLabel scoreLabel;
	private JLabel movesLabel;
	private JFrame startFrame = new JFrame();
	private JFrame restartFrame = new JFrame();
	private JFrame winFrame = new JFrame();
	private JFrame loseFrame = new JFrame();
	
	//Sets variables and creates the main frame
	public Level(int level) {
		this.level = level;
		game.setLevel(level);
		initialize();
	}
	
	//Creates the frame and gives it the proper behaviors; gives the frame elements like text and puts them in the correct spot
	public void initialize() {	
		frame = new JFrame();
		frame.setTitle("Level " + level);
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.setSize(500, 550);
		frame.setLocationRelativeTo(null);
		frame.setResizable(false);
		frame.setLayout(new GridBagLayout());
		frame.getContentPane().setBackground(new Color(83, 170, 207));
		
		gbc.insets = new Insets(5, 10, 0, 15);
		
		//Creates home button
		gbc.gridx = 11;
		gbc.gridy = 0;
		gbc.gridwidth = 4;
		gbc.gridheight = 1;
		JButton homeButton = new JButton("");
		homeButton.setIcon(new ImageIcon(Level.class.getResource("/images/Home.png")));
		homeButton.setPreferredSize(new Dimension(85, 85));
		frame.add(homeButton, gbc);
		
		//Methods called when the home button is pressed
		homeButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				Main.main(null);
				frame.dispose();
				game.deleteGame();
				game = null;
				startFrame.dispose();
				restartFrame.dispose();
				winFrame.dispose();
				loseFrame.dispose();
			}
		});
		
		gbc.insets = new Insets(5, 15, 0, 10);
		
		//Creates restart button
		gbc.gridx = 8;
		JButton restartButton = new JButton("");
		restartButton.setIcon(getRestartIcon());
		restartButton.setPreferredSize(new Dimension(85, 85));
		frame.add(restartButton, gbc);
		
		//Method called when the restart button is pressed
		restartButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				createRestartPanel();
			}
		});
		
		gbc.insets = new Insets(10, 10, 0, 75);
		
		//Creates the title of the level
		gbc.gridx = 3;
		gbc.gridwidth = 7;
		JLabel titleLabel = new JLabel("Level " + level);
		titleLabel.setPreferredSize(new Dimension(150, 50));
		titleLabel.setFont(new Font("Courier Prime", Font.BOLD, 40));
		frame.add(titleLabel, gbc);
		
		//Determines if the level should have a move counter or not
		if (level == 1) {
			gbc.insets = new Insets(20, 5, 25, 5);
			gbc.gridx = 0;
			gbc.gridy = 1;
			gbc.gridwidth = 20;
		} else {
			gbc.insets = new Insets(25, 45, 25, 5);
			gbc.gridx = 8;
			gbc.gridy = 1;
			gbc.gridwidth = 10;
			movesLabel = new JLabel("Moves: " + getLevelsMoves());
			movesLabel.setFont(new Font("Courier Prime", Font.BOLD, 30));
			frame.add(movesLabel, gbc);
			
			gbc.insets = new Insets(25, 5, 25, 45);
			gbc.gridx = 0;
		}
		
		scoreLabel = new JLabel("Score: 0/" + getLevelsScore());
		scoreLabel.setFont(new Font("Courier Prime", Font.BOLD, 30));
		frame.add(scoreLabel, gbc);
		
		createButtons();
		frame.setVisible(true);
		
		createStartPanel();
	}
	
	//Methods called to start a game; gives buttons colors and begins checking for matches
	public void startGame() {
		assignButtons();
		game.addSpecialPiece(Level.this);
		game.routineCheck(Level.this);
	}
	
	//Creates the pop-up that asks the user to start the game
	public void createStartPanel() {
		startFrame.setSize(new Dimension(300, 200));
		startFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		startFrame.setLocationRelativeTo(null);
		startFrame.setResizable(false);
		startFrame.setLayout(new GridBagLayout());
		startFrame.getContentPane().setBackground(new Color(83, 170, 207));
		
		gbc.insets = new Insets(10, 10, 20, 10);
		gbc.gridwidth = 3;
		gbc.gridheight = 1;
		
		gbc.gridx = 0;
		gbc.gridy = 0;
		JLabel title = new JLabel("Start Level " + level + "?");
		title.setFont(new Font("Courier Prime", Font.BOLD, 24));
		startFrame.add(title, gbc);
		
		gbc.insets = new Insets(10, 50, 5, 20);
		gbc.gridwidth = 1;
		
		gbc.gridy = 1;
		JButton startButton = new JButton("Start");
		startButton.setFont(new Font("Courier Prime", Font.BOLD, 15));
		startButton.setBackground(getLevelColor(level));
		startButton.setPreferredSize(new Dimension(75, 45));
		startFrame.add(startButton, gbc);
		
		startButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				startFrame.dispose();
				startFrame = new JFrame();
				startGame();
			}
		});
		
		startFrame.setAlwaysOnTop(true);
		startFrame.setVisible(true);
	}
	
	//Creates the pop-up that asks the user to restart the level
	public void createRestartPanel() {
		restartFrame.setSize(new Dimension(300, 200));
		restartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		restartFrame.setLocationRelativeTo(null);
		restartFrame.setResizable(false);
		restartFrame.setLayout(new GridBagLayout());
		restartFrame.getContentPane().setBackground(new Color(83, 170, 207));
		
		gbc.insets = new Insets(10, 10, 30, 10);
		gbc.gridwidth = 3;
		gbc.gridheight = 1;
		
		gbc.gridx = 0;
		gbc.gridy = 0;
		JLabel title = new JLabel("Do You Want to Restart Level " + level + "?");
		title.setFont(new Font("Courier Prime", Font.BOLD, 16));
		restartFrame.add(title, gbc);
		
		gbc.insets = new Insets(10, 50, 10, 20);
		gbc.gridwidth = 1;
		
		gbc.gridx = 1;
		gbc.gridy = 1;
		JButton yesButton = new JButton("Yes");
		yesButton.setFont(new Font("Courier Prime", Font.BOLD, 13));
		yesButton.setBackground(new Color(84, 232, 74));
		yesButton.setPreferredSize(new Dimension(65, 35));
		restartFrame.add(yesButton, gbc);
		
		yesButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				restartFrame.dispose();
				restartFrame = new JFrame();
				game.deleteGame();
				updateScore(0);;
				game = new GameFunctions();
				game.setLevel(level);
				resetButtons();
				startGame();
			}
		});
		
		gbc.insets = new Insets(10, 20, 10, 50);
		
		gbc.gridx = 2;
		JButton noButton = new JButton("No");
		noButton.setFont(new Font("Courier Prime", Font.BOLD, 13));
		noButton.setBackground(new Color(230, 88, 76));
		noButton.setPreferredSize(new Dimension(65, 35));
		restartFrame.add(noButton, gbc);
		
		noButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				restartFrame.dispose();
				restartFrame = new JFrame();
			}
		});
		
		restartFrame.setVisible(true);
	}
	
	//Creates the frame for when a user wins the level
	public void createWinScreen() {		
		winFrame.setSize(new Dimension(350, 210));
		winFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		winFrame.setLocationRelativeTo(null);
		winFrame.setResizable(false);
		winFrame.setLayout(new GridBagLayout());
		winFrame.getContentPane().setBackground(new Color(83, 170, 207));
		
		gbc.insets = new Insets(10, 10, 20, 10);
		gbc.gridwidth = 3;
		gbc.gridheight = 1;
		
		//Title to tell the user they won the level
		gbc.gridx = 0;
		gbc.gridy = 0;
		JLabel title = new JLabel("You Won Level " + level + "!");
		title.setFont(new Font("Courier Prime", Font.BOLD, 24));
		winFrame.add(title, gbc);
		
		gbc.gridy = 1;
		gbc.gridwidth = 1;
		
		//Creates the restart button
		JButton restartButton = new JButton("Restart");
		restartButton.setFont(new Font("Courier Prime", Font.BOLD, 13));
		restartButton.setBackground(getLevelColor(level));
		restartButton.setPreferredSize(new Dimension(80, 35));
		winFrame.add(restartButton, gbc);
		
		restartButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				winFrame.dispose();
				winFrame = new JFrame();
				game.deleteGame();
				updateScore(0);
				game = new GameFunctions();
				game.setLevel(level);
				resetButtons();
				startGame();
			}
		});
		
		//Determines if the user can move onto the next level (accounts for the fact that there are no levels past level 5)
		if (level < 5) {
			//Creates next level button
			gbc.gridx = 1;
			JButton nextLevelButton = new JButton("Next Level");
			nextLevelButton.setFont(new Font("Courier Prime", Font.BOLD, 13));
			nextLevelButton.setBackground(getLevelColor(level + 1));
			nextLevelButton.setPreferredSize(new Dimension(110, 35));
			winFrame.add(nextLevelButton, gbc);
			
			nextLevelButton.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					winFrame.dispose();
					winFrame = new JFrame();
					frame.dispose();
					game.deleteGame();
					updateScore(0);
					game = null;
					new Level(level + 1);
				}
			});
		}
		
		//Creates the home button
		gbc.gridx = 2;
		JButton homeButton = new JButton("Home");
		homeButton.setFont(new Font("Courier Prime", Font.BOLD, 13));
		homeButton.setBackground(new Color(232, 194, 151));
		homeButton.setPreferredSize(new Dimension(80, 35));
		winFrame.add(homeButton, gbc);
		
		homeButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				winFrame.dispose();
				winFrame = new JFrame();
				game.deleteGame();
				frame.dispose();
				Main.main(null);
			}
		});
		
		winFrame.setAlwaysOnTop(true);
		winFrame.setVisible(true);
	}
	
	//Creates the frame for when a user loses the level
	public void createLoseScreen() {
		loseFrame.setSize(new Dimension(350, 210));
		loseFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		loseFrame.setLocationRelativeTo(null);
		loseFrame.setResizable(false);
		loseFrame.setLayout(new GridBagLayout());
		loseFrame.getContentPane().setBackground(new Color(83, 170, 207));
		
		gbc.insets = new Insets(10, 10, 20, 10);
		gbc.gridwidth = 3;
		gbc.gridheight = 1;
		
		gbc.gridx = 0;
		gbc.gridy = 0;
		JLabel title = new JLabel("You Lost Level " + level);
		title.setFont(new Font("Courier Prime", Font.BOLD, 24));
		loseFrame.add(title, gbc);
		
		gbc.gridy = 1;
		gbc.gridwidth = 1;
		
		//Creates the restart button
		JButton restartButton = new JButton("Restart");
		restartButton.setFont(new Font("Courier Prime", Font.BOLD, 13));
		restartButton.setBackground(getLevelColor(level));
		restartButton.setPreferredSize(new Dimension(80, 35));
		loseFrame.add(restartButton, gbc);
		
		restartButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				winFrame.dispose();
				winFrame = new JFrame();
				game.deleteGame();
				updateScore(0);
				game = new GameFunctions();
				game.setLevel(level);
				resetButtons();
				startGame();
			}
		});
		
		//Creates the home button
		gbc.gridx = 2;
		JButton homeButton = new JButton("Home");
		homeButton.setFont(new Font("Courier Prime", Font.BOLD, 13));
		homeButton.setBackground(new Color(232, 194, 151));
		homeButton.setPreferredSize(new Dimension(80, 35));
		loseFrame.add(homeButton, gbc);
		
		homeButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				loseFrame.dispose();
				frame.dispose();
				game.deleteGame();
				Main.main(null);
			}
		});
		
		loseFrame.setAlwaysOnTop(true);
		loseFrame.setVisible(true);
	}
	
	//Creates all the JButtons that become the board of the game, sets there correct position and dimensions
	public void createButtons() {
		Border defaultBorder = BorderFactory.createLineBorder(new Color(0, 0, 0), 1);
		
		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				JButton b = new JButton("");
				buttons[j][i] = b;
				b.setName("b" + (j) + (i));
				b.setBackground(new Color(133, 145, 215));
				b.setPreferredSize(new Dimension(38, 38));
				b.setBorder(defaultBorder);
				
				if ((j + 4) == 4) {
					gbc.insets = new Insets(0, 65, 0, 0);
				} else {
					gbc.insets = new Insets(0, 0, 0, 0);
				}
				
				gbc.gridx = j + 4;
				gbc.gridy = i + 2;
				gbc.gridwidth = 1;
				gbc.gridheight = 1;
				frame.add(b, gbc);
				
				b.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						game.pieceClicked(Level.this, b);
					}
				});
			}
		}
	}
	
	//Changes the color of each JButton based on their corresponding Piece object
	public void assignButtons() {
		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				if (game.getPiece(i, j).getShape().equals("Square")) {
					buttons[i][j].setIcon(new ImageIcon(game.getPiece(i, j).getImageURL()));
				} else if (game.getPiece(i, j).getShape().equals("Circle")) {
					buttons[i][j].setIcon(new ImageIcon(game.getPiece(i, j).getImageURL()));
				} else if (game.getPiece(i, j).getShape().equals("Diamond")) {
					buttons[i][j].setIcon(new ImageIcon(game.getPiece(i, j).getImageURL()));
				} else if (game.getPiece(i, j).getShape().equals("Triangle")) {
					buttons[i][j].setIcon(new ImageIcon(game.getPiece(i, j).getImageURL()));
				} else if (game.getPiece(i, j).getShape().equals("VArrow")) {
					buttons[i][j].setIcon(new ImageIcon(game.getPiece(i, j).getImageURL()));
				} else if (game.getPiece(i, j).getShape().equals("HArrow")) {
					buttons[i][j].setIcon(new ImageIcon(game.getPiece(i, j).getImageURL()));
				} else if (game.getPiece(i, j).getShape().equals("Bomb")) {
					buttons[i][j].setIcon(new ImageIcon(game.getPiece(i, j).getImageURL()));
				} else if (game.getPiece(i, j).getShape().equals("Lightning")) {
					buttons[i][j].setIcon(new ImageIcon(game.getPiece(i, j).getImageURL()));
				}
			}
		}
	}
	
	//Changes the score label's text to the current score; checks if the user has gotten the required score to win the level
	public void updateScore(int score) {
		scoreLabel.setText("Score: " + score + "/" + getLevelsScore());
		if (score >= getLevelsScore() && !winFrame.isVisible()) {
			createWinScreen();
			if (level < 5) {
				DataManager.changeLevel(level + 1);
			}
		}
	}
	
	//Changes the move label's text to the current number of moves; checks if the user has run out of moves
	public void updateMoves(int moves) {
		if (level != 1) {
			movesLabel.setText("Moves: " + moves);
		}
		if (moves == 0 && level != 1) {
			createLoseScreen();
		}
	}
	
	//Gets the score required to win each level
	public int getLevelsScore() {
		if (level == 1 || level == 2) {
			return 500;
		} else if (level == 3) {
			return 1000;
		} else if (level == 4 || level == 5) {
			return 2500;
		}
		return -1;
	}
	
	//Gets the number of moves that you get at the start of each level
	public int getLevelsMoves() {
		if (level == 2) {
			return 10;
		} else if (level == 3) {
			return 20;
		} else if (level == 4 || level == 5) {
			return 50;
		}
		return -1;
	}

	Border defaultBorder = BorderFactory.createLineBorder(new Color(0, 0, 0), 1);
	
	//Changes all of the buttons border to the default they are initialized with
	public void resetButtons() {
		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				buttons[i][j].setBorder(defaultBorder);
			}
		}
	}
	
	//Gets the specific RGB color used for each level
	public Color getLevelColor(int level) {
		if (level == 1) {
			return new Color(237, 161, 211);
		} else if (level == 2) {
			return new Color(237, 235, 128);
		} else if (level == 3) {
			return new Color(170, 247, 148);
		} else if (level == 4) {
			return new Color(239, 148, 247);
		} else {
			return new Color(242, 160, 153);
		}
	}
	
	//Gets the icon used for the restart button based on what level it is (each level has a different icon with their corresponding color)
	public ImageIcon getRestartIcon() {
		if (level == 1) {
			return new ImageIcon(Level.class.getResource("/images/Lvl1Restart.png"));
		} else if (level == 2) {
			return new ImageIcon(Level.class.getResource("/images/Lvl2Restart.png"));
		} else if (level == 3) {
			return new ImageIcon(Level.class.getResource("/images/Lvl3Restart.png"));
		} else if (level == 4) {
			return new ImageIcon(Level.class.getResource("/images/Lvl4Restart.png"));
		} else {
			return new ImageIcon(Level.class.getResource("/images/Lvl5Restart.png"));
		}
	}
	
	//Returns the JButton object at integers i and j
	public JButton getButton(int i, int j) {
		return buttons[i][j];
	}
} 