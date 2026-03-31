package src;
/**
 * Snake Game Project
 * 
 * Original Tutorial: Bro Code - https://youtu.be/dfhmTyRTCSQ
 * Modifications and new features implemented by Aland Abubakr
 * GitHub: https://github.com/Aland-Abubakr-Kurd
 * Features added:
 *  - Main menu
 *  - Difficulty selection
 *  - Reset game
 *  - AI Auto-Solve (A* algorithm)
 *  - Wrong Move Prevention
 *  - Improved controls and collision logic
 * 
 * AI tools were used to optimize and understand certain algorithms.
 * 
 * License: MIT
 */

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;


// GameStartFrame sets up the Graphical User Interface (GUI) for the main menu.
// It allows the user to select difficulty and toggle special game features.

public class GameStartFrame extends JFrame implements ActionListener {

    // UI Components
    JButton startButton = new JButton("Start");
    JButton exitButton = new JButton("exit");
    JLabel nameLabel = new JLabel();
    JLabel howToLabel1 = new JLabel();
    JLabel howToLabel2 = new JLabel();
    JLabel difficultyLabel = new JLabel();

    // Feature checkboxes (behave like radio buttons - only one can be active)
    JCheckBox autoSolveCheckBox = new JCheckBox("Enable Auto-Solve Path Display");
    JCheckBox wrongMoveCheckBox = new JCheckBox("Enable Wrong Move Prevention");

    // Difficulty combo box (dropdown)
    String[] difficulties = {"Easy", "Normal", "Hard", "Extreme"};
    JComboBox<String> difficultyComboBox = new JComboBox<>(difficulties);

    GameStartFrame() {
        // Basic window setup
        this.setTitle("Snake Game");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(600, 600);
        this.getContentPane().setBackground(new Color(15, 15, 15));
        this.setResizable(false);
        this.setLocationRelativeTo(null);
        this.setLayout(null); // Absolute positioning is used for manual placement

        // Title styling
        nameLabel.setText("Snake Game");
        nameLabel.setFont(new Font(null, Font.BOLD | Font.ITALIC, 75));
        nameLabel.setBounds(29, 50, 540, 80);
        nameLabel.setHorizontalAlignment(JLabel.CENTER);
        nameLabel.setForeground(Color.GREEN);

        // Buttons
        startButton.setBounds(200, 180, 200, 80);
        startButton.addActionListener(this);
        startButton.setFont(new Font(null, Font.BOLD, 35));

        exitButton.setBounds(200, 280, 200, 80);
        exitButton.addActionListener(this);
        exitButton.setFont(new Font(null, Font.BOLD, 35));

        // Setup checkboxes with mutually exclusive logic (if one is checked, uncheck the other)
        autoSolveCheckBox.setBounds(162, 380, 320, 30);
        autoSolveCheckBox.setFont(new Font(null, Font.PLAIN, 16));
        autoSolveCheckBox.setForeground(Color.WHITE);
        autoSolveCheckBox.setBackground(new Color(15, 15, 15));
        autoSolveCheckBox.setFocusable(false);
        autoSolveCheckBox.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    wrongMoveCheckBox.setSelected(false);
                }
            }
        });

        wrongMoveCheckBox.setBounds(162, 415, 320, 30);
        wrongMoveCheckBox.setFont(new Font(null, Font.PLAIN, 16));
        wrongMoveCheckBox.setForeground(Color.WHITE);
        wrongMoveCheckBox.setBackground(new Color(15, 15, 15));
        wrongMoveCheckBox.setFocusable(false);
        wrongMoveCheckBox.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    autoSolveCheckBox.setSelected(false);
                }
            }
        });

        // Setup difficulty dropdown selection
        difficultyLabel.setText("Difficulty:");
        difficultyLabel.setFont(new Font(null, Font.BOLD, 18));
        difficultyLabel.setBounds(200, 140, 100, 30);
        difficultyLabel.setForeground(Color.WHITE);

        difficultyComboBox.setBounds(290, 141, 120, 30);
        difficultyComboBox.setFont(new Font(null, Font.PLAIN, 16));
        difficultyComboBox.setSelectedIndex(1); // Default to "Normal"
        difficultyComboBox.setFocusable(false);

        // Instructions
        howToLabel1.setText("Use the (Up,Down,Right,Left) buttons");
        howToLabel1.setFont(new Font(null, Font.PLAIN, 18));
        howToLabel1.setBounds(100, 470, 400, 50);
        howToLabel1.setForeground(Color.WHITE);
        howToLabel1.setHorizontalAlignment(JLabel.CENTER);

        howToLabel2.setText("on your keyboard to control the snake");
        howToLabel2.setFont(new Font(null, Font.PLAIN, 18));
        howToLabel2.setBounds(100, 500, 400, 50);
        howToLabel2.setForeground(Color.WHITE);
        howToLabel2.setHorizontalAlignment(JLabel.CENTER);

        // Add all components to the frame
        this.add(nameLabel);
        this.add(difficultyLabel);
        this.add(difficultyComboBox);
        this.add(autoSolveCheckBox);
        this.add(wrongMoveCheckBox);
        this.add(howToLabel1);
        this.add(howToLabel2);
        this.add(startButton);
        this.add(exitButton);
        this.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Start game button logic: pass all chosen settings into the new GameFrame
        if (e.getSource() == startButton) {
            boolean autoSolve = autoSolveCheckBox.isSelected();
            boolean wrongMove = wrongMoveCheckBox.isSelected();
            int difficultyIndex = difficultyComboBox.getSelectedIndex();
            new GameFrame(autoSolve, wrongMove, difficultyIndex);
            this.dispose(); // Close the menu
        }
        if (e.getSource() == exitButton) {
            System.exit(0);
        }
    }
}