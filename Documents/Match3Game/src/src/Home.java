package src;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;

public class Home extends Main {
	
	private JFrame frame;
	private GridBagConstraints gbc = new GridBagConstraints();
	private ArrayList<JButton> buttons = new ArrayList<JButton>();
	
	//Creates the main frame
	public Home() {
		initialize();
	}
	
	//Initializes the frame, buttons, and title; spaces and colors them correctly
	public void initialize() {
		frame = new JFrame();
		frame.setTitle("Home");
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.setSize(500, 550);
		frame.setLocationRelativeTo(null);
		frame.setResizable(false);
		frame.setLayout(new GridBagLayout());
		frame.getContentPane().setBackground(new Color(83, 170, 207));
		
		Dimension d = new Dimension(100, 50);
		
		//Title creation
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.gridwidth = 10;
		gbc.insets = new Insets(0, 0, 45, 0);
		JLabel title = new JLabel("Match 3!");
		title.setFont(new Font("Courier Prime", Font.BOLD, 50));
		frame.add(title, gbc);
		
		gbc.insets = new Insets(10, 10, 10, 10);
		
		//Level buttons creation
		gbc.gridx = 0;
		gbc.gridy = 1;
		JButton levelOne = new JButton("Level 1");
		buttons.add(levelOne);
		levelOne.setPreferredSize(d);
		levelOne.setBackground(new Color(237, 161, 211));
		levelOne.setFont(new Font("Courier Prime", Font.BOLD, 13));
		frame.add(levelOne, gbc);
		
		levelOne.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new Level(1);
				frame.dispose();
			}
		});
		
		gbc.gridy = 2;
		JButton levelTwo = new JButton("Level 2");
		buttons.add(levelTwo);
		levelTwo.setPreferredSize(d);
		levelTwo.setBackground(new Color(237, 235, 128));
		levelTwo.setFont(new Font("Courier Prime", Font.BOLD, 13));
		frame.add(levelTwo, gbc);
		
		levelTwo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new Level(2);
				frame.dispose();
			}
		});
		
		gbc.gridy = 3;
		JButton levelThree = new JButton("Level 3");
		buttons.add(levelThree);
		levelThree.setPreferredSize(d);
		levelThree.setBackground(new Color(170, 247, 148));
		levelThree.setFont(new Font("Courier Prime", Font.BOLD, 13));
		frame.add(levelThree, gbc);
		
		levelThree.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new Level(3);
				frame.dispose();
			}
		});
		
		gbc.gridy = 4;
		JButton levelFour = new JButton("Level 4");
		buttons.add(levelFour);
		levelFour.setPreferredSize(d);
		levelFour.setBackground(new Color(239, 148, 247));
		levelFour.setFont(new Font("Courier Prime", Font.BOLD, 13));
		frame.add(levelFour, gbc);
		
		levelFour.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new Level(4);
				frame.dispose();
			}
		});
		
		gbc.insets = new Insets(10, 10, 50, 10);
		
		gbc.gridy = 5;
		JButton levelFive = new JButton("Level 5");
		buttons.add(levelFive);
		levelFive.setPreferredSize(d);
		levelFive.setBackground(new Color(242, 160, 153));
		levelFive.setFont(new Font("Courier Prime", Font.BOLD, 13));
		frame.add(levelFive, gbc);
		
		levelFive.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new Level(5);
				frame.dispose();
			}
		});
		
		frame.setVisible(true);
	}
	
	//Takes the contents of the save file and disables level buttons if they are not yet unlocked
	public void getSave(ArrayList<String> fileContents) {
		for (int i = 0; i < fileContents.size(); i++) {
			if (fileContents.get(i).equals("Level " + (i + 1) + ": false")) {
				buttons.get(i).setEnabled(false);
			}
		}
	}
}