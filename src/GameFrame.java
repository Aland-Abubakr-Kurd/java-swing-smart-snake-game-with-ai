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
import javax.swing.JFrame;

// GameFrame acts as the main window container holding the actual game panel.
// It takes the settings selected from the start menu and passes them to the game.

public class GameFrame extends JFrame {

    // Constructor used when starting a new game from the menu
    GameFrame(boolean autoSolve, boolean wrongMovePrevention, int difficulty) {
        // Create the game panel with the chosen settings
        GamePanel panel = new GamePanel(this, autoSolve, wrongMovePrevention, difficulty);
        this.add(panel);

        this.setTitle("Snake Game");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);
        this.getContentPane().setBackground(Color.BLACK);
        this.pack(); // Sizes the frame so that all its contents are at or above their preferred sizes
        this.setLocationRelativeTo(null); // Centers the window on the screen
        this.setVisible(true);
    }

    // Constructor used to return to the main menu (closes current game, opens menu)
    GameFrame(int a) {
        this.dispose(); // Destroy the current game window
        new SnakeGame(); // Start over
    }
}